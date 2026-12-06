import uuid

from fastapi.testclient import TestClient

from app.main import app, SessionLocal, User, SessionToken, hasher


def test_health():
    assert TestClient(app).get("/health").status_code == 200


def test_mfa_pending_token_cannot_bypass_enrollment_with_query_parameter():
    username = f"zeus-{uuid.uuid4().hex[:12]}"
    password = "Strong-Test-Password-2026!"
    session = SessionLocal()
    user = User(username=username, password_hash=hasher.hash(password), role="ZEUS", approved=True)
    session.add(user)
    session.commit()
    user_id = user.id
    session.close()

    client = TestClient(app)
    login = client.post("/v1/login", json={"username": username, "password": password})
    assert login.status_code == 200
    assert login.json()["mfa_setup_required"] is True
    enrollment_token = login.json()["enrollment_token"]

    response = client.get(
        "/v1/admin/users",
        headers={"Authorization": f"Bearer {enrollment_token}"},
        params={"allow_mfa_pending": "true"},
    )
    assert response.status_code == 403
    assert response.json()["detail"] == "MFA setup must be completed first"

    cleanup = SessionLocal()
    cleanup.query(SessionToken).filter(SessionToken.user_id == user_id).delete()
    cleanup.query(User).filter(User.id == user_id).delete()
    cleanup.commit()
    cleanup.close()
