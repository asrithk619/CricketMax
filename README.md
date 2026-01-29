CricketMax — Cricket Batting Analyzer

CricketMax is a computer-vision + ML system that analyzes cricket batting footage and outputs actionable performance metrics (timing, bat path, contact quality, footwork cues). It’s designed to work on real training videos and provide fast feedback for players and coaches.

## What it does
- Detects key phases of a batting shot (setup, backlift, downswing, contact, follow-through)
- Tracks bat + player motion to compute metrics like swing speed proxies, bat-angle changes, and timing consistency
- Generates a per-session report and trendlines across sessions
- Designed for low-latency processing and scalable deployment

## Tech stack
- **CV/ML:** OpenCV, PyTorch
- **Backend:** Java Spring Boot (API + session management)
- **Infra:** AWS ECS (containerized inference), DynamoDB (session + metric storage)

## Architecture (high-level)
1. **Upload/ingest:** Video uploaded via API
2. **Preprocess:** Frame sampling, stabilization/light normalization (as needed)
3. **Inference:** Keypoint/object detection + temporal segmentation (PyTorch)
4. **Postprocess:** Metric extraction + smoothing + shot segmentation
5. **Serve results:** Store metrics, return report + visual overlays

## Getting started (local dev)
### Prerequisites
- Python 3.10+
- Java 17+
- Docker
