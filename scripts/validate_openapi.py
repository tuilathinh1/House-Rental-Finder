"""Validate the OpenAPI document and detect undocumented API controller routes.

Install the optional documentation checks with:
    python -m pip install -r docs/requirements.txt
"""
from pathlib import Path
import re

import yaml
from openapi_spec_validator import validate

ROOT = Path(__file__).resolve().parents[1]
SPEC = ROOT / "docs" / "openapi.yaml"
CONTROLLERS = ROOT / "backend" / "src" / "main" / "java" / "com" / "university" / "houserental" / "controller" / "api"
SOURCES = {
    "AppApiController.java": "/api/v1",
    "ListingApiController.java": "/api/v1/listings",
    "AmenityApiController.java": "/api/v1/amenities",
    "CsrfApiController.java": "",
}


def main():
    with SPEC.open(encoding="utf-8") as stream:
        spec = yaml.safe_load(stream)
    validate(spec)
    actual = set()
    pattern = r'@(Get|Post|Put|Delete|Patch)Mapping(?:\(\s*"([^"]*)"\s*\))?'
    for filename, prefix in SOURCES.items():
        source = (CONTROLLERS / filename).read_text(encoding="utf-8")
        for method, suffix in re.findall(pattern, source):
            actual.add((method.lower(), prefix + suffix))
    missing = sorted((method, path) for method, path in actual
                     if method not in spec["paths"].get(path, {}))
    if missing:
        for method, path in missing:
            print(f"Missing: {method.upper()} {path}")
        raise SystemExit(1)
    print(f"OpenAPI syntax valid; {len(actual)} API controller operations documented.")
    print("Route coverage does not prove that every runtime response matches the spec.")


if __name__ == "__main__":
    main()
