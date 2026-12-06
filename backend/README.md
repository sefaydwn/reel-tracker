# Backend

## Local setup

Use Python 3.11 or newer.

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload
```

Health check: `GET http://127.0.0.1:8000/health`

Run tests from this directory:

```bash
pytest
```

No Instagram credentials or API tokens are required for the health-check skeleton. Add secrets only through deployment environment configuration; never commit them.
