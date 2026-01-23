#include <opencv2/opencv.hpp>
#include <iostream>
#include <numeric>

struct SwingMetrics {
    double swing_plane_deg;
    double backlift_deg;
    double head_stability_px;
};

SwingMetrics analyzeVideo(const std::string &path) {
    cv::VideoCapture cap(path);
    if (!cap.isOpened()) {
        throw std::runtime_error("Failed to open video: " + path);
    }

    cv::Mat prevGray;
    std::vector<cv::Point2f> prevPts;

    double angleSum = 0.0;
    double backliftSum = 0.0;
    std::vector<double> headOffsets;
    int samples = 0;

    cv::Mat frame;
    int frameIndex = 0;
    while (cap.read(frame)) {
        cv::Mat gray;
        cv::cvtColor(frame, gray, cv::COLOR_BGR2GRAY);

        if (frameIndex == 0) {
            cv::goodFeaturesToTrack(gray, prevPts, 200, 0.01, 10);
            prevGray = gray;
            frameIndex++;
            continue;
        }

        std::vector<cv::Point2f> nextPts;
        std::vector<unsigned char> status;
        std::vector<float> err;
        cv::calcOpticalFlowPyrLK(prevGray, gray, prevPts, nextPts, status, err);

        std::vector<double> angles;
        std::vector<double> backliftAngles;
        for (size_t i = 0; i < prevPts.size(); ++i) {
            if (!status[i]) {
                continue;
            }
            cv::Point2f delta = nextPts[i] - prevPts[i];
            double angle = std::atan2(delta.y, delta.x) * 180.0 / CV_PI;
            angles.push_back(angle);
            backliftAngles.push_back(std::abs(angle));
        }

        if (!angles.empty()) {
            double avgAngle = std::accumulate(angles.begin(), angles.end(), 0.0) / angles.size();
            double avgBacklift = std::accumulate(backliftAngles.begin(), backliftAngles.end(), 0.0) / backliftAngles.size();
            angleSum += avgAngle;
            backliftSum += avgBacklift;
            samples++;
        }

        cv::Scalar meanIntensity = cv::mean(gray);
        headOffsets.push_back(meanIntensity[0]);

        prevGray = gray;
        prevPts = nextPts;
        frameIndex++;
    }

    if (samples == 0) {
        return {0.0, 0.0, 0.0};
    }

    double avgSwing = angleSum / samples;
    double avgBacklift = backliftSum / samples;

    double meanHead = std::accumulate(headOffsets.begin(), headOffsets.end(), 0.0) / headOffsets.size();
    double variance = 0.0;
    for (double v : headOffsets) {
        variance += (v - meanHead) * (v - meanHead);
    }
    variance /= static_cast<double>(headOffsets.size());

    return {avgSwing, avgBacklift, std::sqrt(variance)};
}

int main(int argc, char **argv) {
    if (argc < 2) {
        std::cerr << "Usage: cricmax_analyzer <video_path>" << std::endl;
        return 1;
    }

    try {
        SwingMetrics metrics = analyzeVideo(argv[1]);
        std::cout << "Swing plane (deg): " << metrics.swing_plane_deg << std::endl;
        std::cout << "Backlift angle (deg): " << metrics.backlift_deg << std::endl;
        std::cout << "Head stability (stddev): " << metrics.head_stability_px << std::endl;
    } catch (const std::exception &ex) {
        std::cerr << ex.what() << std::endl;
        return 1;
    }

    return 0;
}
