#!/bin/bash
NAMESPACE="${1:-codebase_b1744_app}"
docker build -t "$NAMESPACE" .