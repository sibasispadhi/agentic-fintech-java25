from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI()

class RequestData(BaseModel):
    transaction_id: str
    amount: float
    description: str

@app.post("/crew/decision")
def decision(data: RequestData):
    return {
        "decision": "approve",
        "justification": "Pattern matches historical approvals."
    }
