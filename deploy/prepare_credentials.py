"""Render application/CNPG Secret manifests to stdout; never applies them."""
import base64
import json
import secrets

def main():
    password = {s: secrets.token_urlsafe(24) for s in ("user", "posting", "application")}
    # Generate printable key bytes, then encode identically for Java and the plugin.
    jwt = base64.urlsafe_b64encode(secrets.token_urlsafe(48).encode()).decode()
    data = {f"{s}-db-password": value for s,value in password.items()}
    data.update({"internal-token": secrets.token_urlsafe(32), "jwt-secret-base64": jwt,
                 "s3-access-key": "recruiting", "s3-secret-key": secrets.token_urlsafe(32)})
    items=[{"apiVersion":"v1","kind":"Secret","metadata":{"name":"recruiting-credentials","namespace":"recruiting-lab"},"type":"Opaque","stringData":data}]
    for service, value in password.items():
        items.append({"apiVersion":"v1","kind":"Secret","metadata":{"name":f"{service}-db","namespace":"recruiting-lab"},"type":"kubernetes.io/basic-auth","stringData":{"username":f"{service}_service","password":value}})
    print(json.dumps({"apiVersion":"v1","kind":"List","items":items}, indent=2))

if __name__ == "__main__":
    main()
