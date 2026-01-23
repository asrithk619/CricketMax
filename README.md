# Cricket Batting Analyzer (Minimal)

This repository contains a minimal, end-to-end scaffold for the resume project:

- **C++/OpenCV**: A lightweight video analyzer that extracts swing-plane, backlift, and head-stability signals from training footage.
- **Java/Spring Boot**: A REST API for session reports.
- **PyTorch**: A placeholder keypoint stats job that could be run on ECS and store results in DynamoDB.
- **AWS config**: ECS task definition + DynamoDB table config for the keypoint stats worker.

## C++ OpenCV Analyzer

```bash
cd cpp-analyzer
cmake -S . -B build
cmake --build build
./build/cricmax_analyzer /path/to/video.mp4
```

## Spring Boot API

```bash
cd backend
mvn spring-boot:run
```

Sample payload:

```json
{
  "playerName": "A. Sharma",
  "swingPlane": 12.4,
  "backliftAngle": 43.1,
  "headStability": 1.8
}
```

Endpoints:

- `GET /api/sessions`
- `GET /api/sessions/{id}`
- `POST /api/sessions`

## PyTorch Keypoint Stats

```bash
cd ml
python inference.py --frames 120 --keypoints 17 --output session_stats.json
```

## AWS Infrastructure (Sample)

- `infra/ecs-task-definition.json` describes the ECS task for the PyTorch worker.
- `infra/dynamodb-table.json` defines the DynamoDB table used for keypoint stats.

## Notes

This is a minimal implementation meant to demonstrate the architecture described in the resume entry. It can be expanded with real keypoint models, persistent storage, and production-ready deployment workflows.
