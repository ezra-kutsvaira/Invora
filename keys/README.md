# Local JWT signing keys

Generate a private RSA key and matching public key for local development:

```sh
mkdir -p keys
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out keys/private-key.pem
openssl pkey -in keys/private-key.pem -pubout -out keys/public-key.pem
```

The application expects a PKCS#8 private key and an X.509 public key. The PEM files are ignored by Git. Never commit a production private key; provision production keys through a secret manager or protected mounted files.
