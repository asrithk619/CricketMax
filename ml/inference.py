import argparse
import json
from dataclasses import dataclass
from typing import List

import torch


@dataclass
class KeypointStats:
    frame_count: int
    avg_confidence: float
    mean_x: float
    mean_y: float


def generate_keypoints(frames: int, keypoints: int) -> torch.Tensor:
    torch.manual_seed(42)
    return torch.rand(frames, keypoints, 3)


def summarize_keypoints(tensor: torch.Tensor) -> KeypointStats:
    confidences = tensor[..., 2]
    coords = tensor[..., :2]
    return KeypointStats(
        frame_count=tensor.shape[0],
        avg_confidence=float(confidences.mean().item()),
        mean_x=float(coords[..., 0].mean().item()),
        mean_y=float(coords[..., 1].mean().item()),
    )


def main() -> None:
    parser = argparse.ArgumentParser(description="Run a lightweight PyTorch keypoint summary job.")
    parser.add_argument("--frames", type=int, default=60)
    parser.add_argument("--keypoints", type=int, default=17)
    parser.add_argument("--output", type=str, default="session_stats.json")
    args = parser.parse_args()

    keypoints = generate_keypoints(args.frames, args.keypoints)
    stats = summarize_keypoints(keypoints)

    payload = {
        "frameCount": stats.frame_count,
        "avgConfidence": stats.avg_confidence,
        "meanX": stats.mean_x,
        "meanY": stats.mean_y,
    }

    with open(args.output, "w", encoding="utf-8") as handle:
        json.dump(payload, handle, indent=2)

    print(json.dumps(payload, indent=2))


if __name__ == "__main__":
    main()
