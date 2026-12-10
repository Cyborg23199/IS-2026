import os
import firebase_admin
from firebase_admin import credentials, messaging

cred = None
try:
    json_secrets = os.path.join(os.path.dirname(__file__), "serviceAccount.json")
    cred = credentials.Certificate(json_secrets)
    firebase_admin.initialize_app(cred)
    print("Firebase Admin inicializado correctamente.")
except Exception as e:
    print(f"Error al inicializar Firebase Admin: {e}")
    cred = None

def notificar_amigos(tokens, body):
    if not tokens or cred is None:
        print("No hay tokens o Firebase no está inicializado. No se envían notificaciones.")
        return

    try:
        notification_payload = messaging.Notification(
            title="Amigos",
            body=body
        )
        message = messaging.MulticastMessage(
            notification=notification_payload,
            tokens=tokens
        )
        response = messaging.send_each_for_multicast(message)
        print(f"Notificaciones enviadas. Éxitos: {response.success_count}, Fallos: {response.failure_count}")
    except Exception as e:
        print(f"Error al enviar notificaciones FCM: {e}")