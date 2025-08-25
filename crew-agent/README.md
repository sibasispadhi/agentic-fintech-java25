# CrewAI FastAPI Agent Setup

## 1. Create Virtual Environment
python3 -m venv venv

## 2. Activate Virtual Environment
source venv/bin/activate

## 3. Install Dependencies
pip install crewai fastapi uvicorn langchain pydantic

## 4. Run the FastAPI App
uvicorn main:app --reload --port 8001

---

This agent receives POST requests at `/crew/decision` and returns a static approval response. Edit `main.py` to add more logic as needed.
