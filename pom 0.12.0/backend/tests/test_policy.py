import uuid

from fastapi.testclient import TestClient

from app.main import app, SessionLocal, User, SessionToken, Config, hasher, token_for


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


def test_only_zeus_can_grant_cosmo_exception_to_admin():
    session = SessionLocal()
    suffix = uuid.uuid4().hex[:12]
    zeus = User(username=f"zeus-{suffix}", password_hash=hasher.hash("Zeus-Test-Password-2026!"), role="ZEUS", approved=True)
    ade = User(username=f"ade-{suffix}", password_hash=hasher.hash("Ade-Test-Password-2026!"), role="ADE", approved=True)
    admin = User(username=f"admin-{suffix}", password_hash=hasher.hash("Admin-Test-Password-2026!"), role="ADMIN", approved=True)
    session.add_all([zeus, ade, admin])
    session.commit()
    zeus_id, ade_id, admin_id = zeus.id, ade.id, admin.id
    zeus_token = token_for(session, zeus)
    ade_token = token_for(session, ade)
    admin_token = token_for(session, admin)
    session.close()

    client = TestClient(app)
    admin_headers = {"Authorization": f"Bearer {admin_token}"}
    ade_headers = {"Authorization": f"Bearer {ade_token}"}
    zeus_headers = {"Authorization": f"Bearer {zeus_token}"}

    # An approved ADMIN still cannot enter COSMO or administer users by default.
    assert client.get("/v1/cosmo", headers=admin_headers).status_code == 403
    assert client.get("/v1/admin/users", headers=admin_headers).status_code == 403
    assert client.post(
        "/v1/admin/cosmo-approval",
        headers=ade_headers,
        json={"user_id": admin_id, "approved": True},
    ).status_code == 403
    # ADE can manage ordinary admin accounts, but this must clear any COSMO exception.
    assign = client.post(
        "/v1/admin/assign",
        headers=ade_headers,
        json={"user_id": admin_id, "role": "ADMIN", "approved": True},
    )
    assert assign.status_code == 200
    assert client.get("/v1/cosmo", headers=admin_headers).status_code == 403
    grant = client.post(
        "/v1/admin/cosmo-approval",
        headers=zeus_headers,
        json={"user_id": admin_id, "approved": True},
    )
    assert grant.status_code == 200
    assert client.get("/v1/cosmo", headers=admin_headers).status_code == 200

    cleanup = SessionLocal()
    cleanup.query(Config).filter(Config.key == f"cosmo.approved.{admin_id}").delete()
    cleanup.query(SessionToken).filter(SessionToken.user_id.in_([zeus_id, ade_id, admin_id])).delete(synchronize_session=False)
    cleanup.query(User).filter(User.id.in_([zeus_id, ade_id, admin_id])).delete(synchronize_session=False)
    cleanup.commit()
    cleanup.close()
