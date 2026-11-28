# CricketMax — Cricket Strategy Copilot

Replay the first innings of the 2024 IPL final between Sunrisers Hyderabad and Kolkata Knight Riders. Step through 19 over starts, compare up to three eligible bowlers, and select one to inspect their history against the striker.

Use **Reveal actual bowler and result** to see who bowled the over, how many runs and wickets followed, and whether the captain chose one of the recommended bowlers.

## Run locally

With Docker Compose installed, run `docker compose up --build` from the repository root. Open [the replay](http://localhost:8080). The app serves the React build and Spring Boot API from one port. PostgreSQL loads the included deliveries on first initialization. Run `python3 strategy/check.py` against the running stack to check the fixture and API.

## Strategy API

- `GET /api/matchups?batter=TM%20Head&bowler=MA%20Starc` returns balls faced, batter runs, bowler-credited dismissals, legal balls and dot-ball rate. The rate is a fraction of legal deliveries with zero total runs. An empty legal-ball sample returns a null rate.
- `POST /api/strategy/next-bowler` accepts a striker, upcoming over (1–20), previous bowler and each candidate's over quota remaining. The baseline ranks eligible bowlers by runs conceded per six legal balls in overs 1–6, 7–15 or 16–20. Ties favor larger samples, then alphabetical order. Candidates without phase history appear last. The striker determines the matchup shown alongside the ranking.

Example request body:

```json
{"batter":"TM Head","over":2,"previousBowler":"MA Starc","candidates":[{"bowler":"MA Starc","oversRemaining":3},{"bowler":"VG Arora","oversRemaining":4}]}
```

## Replay data

The historical sample contains 1,534 deliveries bowled by Kolkata across 13 matches in the 2024 IPL before the final. The replay uses a fixed shortlist of six Kolkata bowlers and the score, striker and quotas at each over start. It follows the recorded innings when you advance, regardless of which candidate you inspect.

The delivery CSV and over-start snapshots are derived from [Cricsheet's IPL JSON archive](https://cricsheet.org/downloads/ipl_male_json.zip), including final 1426312. Cricsheet makes these data available under the [Open Data Commons Attribution License 1.0](https://cricsheet.org/licensing/). To regenerate both fixtures, run `python3 strategy/prepare.py /path/to/ipl_male_json.zip`.

## Batting analysis tools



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

## AWS Infrastructure

- `infra/ecs-task-definition.json` describes the ECS task for the PyTorch worker.
- `infra/dynamodb-table.json` defines the DynamoDB table used for keypoint stats.

