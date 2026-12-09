from datetime import datetime, timezone
from flask import Blueprint, jsonify, request
from models import Notification, NotificationPreference, db

notifications_bp = Blueprint("notifications", __name__, url_prefix="/api/notifications")


@notifications_bp.get("")
def list_notifications():
    """List notifications with optional userId and status filters
    ---
    tags:
      - Notifications
    parameters:
      - name: userId
        in: query
        type: string
        required: false
      - name: status
        in: query
        type: string
        required: false
    responses:
      200:
        description: List of notifications
    """
    query = Notification.query
    user_id = request.args.get("userId")
    status = request.args.get("status")
    if user_id:
        query = query.filter_by(user_id=user_id.strip())
    if status:
        query = query.filter_by(status=status.strip().upper())
    items = query.order_by(Notification.created_at.desc()).all()
    return jsonify([n.to_dict() for n in items])


@notifications_bp.get("/<user_id>")
def get_user_notifications(user_id: str):
    """Get notifications for a specific user
    ---
    tags:
      - Notifications
    parameters:
      - name: user_id
        in: path
        type: string
        required: true
    responses:
      200:
        description: User notifications
    """
    items = Notification.query.filter_by(user_id=user_id.strip()).order_by(Notification.created_at.desc()).all()
    return jsonify([n.to_dict() for n in items])


@notifications_bp.post("")
def create_notification():
    """Create a notification
    ---
    tags:
      - Notifications
    parameters:
      - in: body
        name: body
        required: true
        schema:
          type: object
          required: [userId, title, message]
          properties:
            userId: {type: string, example: "citizen"}
            title: {type: string, example: "Collection Completed"}
            message: {type: string, example: "Your pickup request #1 is complete."}
            category: {type: string, example: "COLLECTION"}
            sourceService: {type: string, example: "collection"}
    responses:
      201:
        description: Notification created
      400:
        description: Validation error
    """
    data = request.get_json(silent=True) or {}
    user_id = (data.get("userId") or "").strip()
    title = (data.get("title") or "").strip()
    message = (data.get("message") or "").strip()
    if not user_id or not title or not message:
        return jsonify({"error": "Bad Request", "message": "userId, title and message are required"}), 400

    pref = NotificationPreference.query.filter_by(user_id=user_id).first()
    if pref and not pref.in_app_enabled:
        return jsonify({"skipped": True, "reason": "In-app notifications disabled by user"}), 200

    notif = Notification(
        user_id=user_id,
        title=title[:160],
        message=message[:600],
        category=(data.get("category") or "SYSTEM").strip().upper()[:50],
        source_service=(data.get("sourceService") or "system").strip()[:80],
        status="UNREAD",
    )
    db.session.add(notif)
    db.session.commit()
    return jsonify(notif.to_dict()), 201


@notifications_bp.patch("/<int:notif_id>/read")
def mark_as_read(notif_id: int):
    """Mark a notification as READ
    ---
    tags:
      - Notifications
    parameters:
      - name: notif_id
        in: path
        type: integer
        required: true
    responses:
      200:
        description: Marked as READ
      404:
        description: Notification not found
    """
    notif = db.session.get(Notification, notif_id)
    if not notif:
        return jsonify({"error": "Not Found", "message": f"Notification {notif_id} not found"}), 404
    notif.status = "READ"
    db.session.commit()
    return jsonify(notif.to_dict())


@notifications_bp.delete("/<int:notif_id>")
def delete_notification(notif_id: int):
    """Delete a notification
    ---
    tags:
      - Notifications
    parameters:
      - name: notif_id
        in: path
        type: integer
        required: true
    responses:
      204:
        description: Deleted
      404:
        description: Not found
    """
    notif = db.session.get(Notification, notif_id)
    if not notif:
        return jsonify({"error": "Not Found", "message": f"Notification {notif_id} not found"}), 404
    db.session.delete(notif)
    db.session.commit()
    return "", 204


@notifications_bp.get("/preferences/<user_id>")
def get_preferences(user_id: str):
    """Get notification preferences for a user
    ---
    tags:
      - Preferences
    parameters:
      - name: user_id
        in: path
        type: string
        required: true
    responses:
      200:
        description: Preferences returned
    """
    pref = NotificationPreference.query.filter_by(user_id=user_id.strip()).first()
    if not pref:
        return jsonify({"userId": user_id.strip(), "inAppEnabled": True, "emailEnabled": True})
    return jsonify(pref.to_dict())


@notifications_bp.put("/preferences/<user_id>")
def update_preferences(user_id: str):
    """Update notification preferences for a user
    ---
    tags:
      - Preferences
    parameters:
      - name: user_id
        in: path
        type: string
        required: true
      - in: body
        name: body
        schema:
          type: object
          properties:
            inAppEnabled: {type: boolean}
            emailEnabled: {type: boolean}
    responses:
      200:
        description: Preferences updated
    """
    data = request.get_json(silent=True) or {}
    uid = user_id.strip()
    pref = NotificationPreference.query.filter_by(user_id=uid).first()
    if not pref:
        pref = NotificationPreference(user_id=uid)
        db.session.add(pref)
    if "inAppEnabled" in data:
        pref.in_app_enabled = bool(data["inAppEnabled"])
    if "emailEnabled" in data:
        pref.email_enabled = bool(data["emailEnabled"])
    pref.updated_at = datetime.now(timezone.utc)
    db.session.commit()
    return jsonify(pref.to_dict())
