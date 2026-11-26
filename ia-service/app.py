from fastapi import FastAPI

app = FastAPI(title="NexaPrint IA Service")

@app.get("/health")
def health():
    return {"status": "ok"}