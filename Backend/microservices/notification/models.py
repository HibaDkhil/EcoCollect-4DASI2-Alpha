from datetime import datetime, timezone
from flask_sqlalchemy import SQLAlchemy

db = SQLAlchemy()


class Notification(db.Model):
    __tablename__ = "notifications"

    id = db.Column(db.Integer, primary_key=True, autoincrement=True)
    user_id = db.Column(db.String(120), nullable=False, index=True)
    title = db.Column(db.String(160), nullable=False)
    message = db.Column(db.String(600), nullable=False)
    category = db.Column(db.String(50), nullable=False, default="SYSTEM")
    source_service = db.Column(db.String(80), nullable=False, default="system")
    status = db.Column(db.String(20), nullable=False, default="UNREAD")
    created_at = db.Column(db.DateTime, nullable=False, default=lambda: datetime.now(timezone.utc))

    def to_dict(self) -> dict:
        return {
            "id": self.id,
            "userId": self.user_id,
            "title": self.title,
            "message": self.message,
            "category": self.category,
            "sourceService": self.source_service,
            "status": self.status,
            "createdAt": self.created_at.isoformat() if self.created_at else None,
        }


class NotificationPreference(db.Model):
    __tablename__ = "notification_preferences"

    id = db.Column(db.Integer, primary_key=True, autoincrement=True)
    user_id = db.Column(db.String(120), nullable=False, unique=True)
    in_app_enabled = db.Column(db.Boolean, nullable=False, default=True)
    email_enabled = db.Column(db.Boolean, nullable=False, default=True)
    updated_at = db.Column(db.DateTime, nullable=False, default=lambda: datetime.now(timezone.utc))

    def to_dict(self) -> dict:
        return {
            "userId": self.user_id,
            "inAppEnabled": self.in_app_enabled,
            "emailEnabled": self.email_enabled,
            "updatedAt": self.updated_at.isoformat() if self.updated_at else None,
        }
