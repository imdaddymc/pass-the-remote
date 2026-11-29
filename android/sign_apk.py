"""Build an aligned APK from aapt2 output + classes.dex, then sign it with APK Signature Scheme v2."""
import sys, zipfile, struct, hashlib, io, os, datetime
from cryptography import x509
from cryptography.x509.oid import NameOID
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import rsa, padding

base, dex, keydir, out = sys.argv[1:5]
STORE = ('resources.arsc', '.png')

# --- key ---
os.makedirs(keydir, exist_ok=True)
kp, cp = os.path.join(keydir, 'signing-key.pem'), os.path.join(keydir, 'signing-cert.pem')
if not os.path.exists(kp):
    key = rsa.generate_private_key(public_exponent=65537, key_size=2048)
    name = x509.Name([x509.NameAttribute(NameOID.COMMON_NAME, 'Pass the Remote')])
    now = datetime.datetime(2026, 11, 29)
    cert = (x509.CertificateBuilder().subject_name(name).issuer_name(name).public_key(key.public_key())
            .serial_number(x509.random_serial_number()).not_valid_before(now)
            .not_valid_after(now + datetime.timedelta(days=365 * 30)).sign(key, hashes.SHA256()))
    open(kp, 'wb').write(key.private_bytes(serialization.Encoding.PEM, serialization.PrivateFormat.PKCS8, serialization.NoEncryption()))
    open(cp, 'wb').write(cert.public_bytes(serialization.Encoding.PEM))
key = serialization.load_pem_private_key(open(kp, 'rb').read(), None)
cert = x509.load_pem_x509_certificate(open(cp, 'rb').read())

# --- aligned zip ---
src = zipfile.ZipFile(base)
entries = [(i.filename, src.read(i.filename)) for i in src.infolist()]
entries.insert(1, ('classes.dex', open(dex, 'rb').read()))
buf = io.BytesIO()
with zipfile.ZipFile(buf, 'w') as z:
    for name, data in entries:
        zi = zipfile.ZipInfo(name, date_time=(1981, 1, 1, 0, 0, 0))
        stored = name.endswith(STORE)
        zi.compress_type = zipfile.ZIP_STORED if stored else zipfile.ZIP_DEFLATED
        if stored:
            off = buf.tell() + 30 + len(name.encode())
            pad = (-off) % 4
            zi.extra = b'\0' * pad
        z.writestr(zi, data)
apk = buf.getvalue()

# --- locate central directory ---
eocd = apk.rfind(b'PK\x05\x06')
cd_off = struct.unpack('<I', apk[eocd + 16:eocd + 20])[0]
sec1, sec2, sec3 = apk[:cd_off], apk[cd_off:eocd], apk[eocd:]

def lp(b): return struct.pack('<I', len(b)) + b
def chunks(b):
    for i in range(0, len(b), 1 << 20):
        yield b[i:i + (1 << 20)]
ds = [hashlib.sha256(b'\xa5' + struct.pack('<I', len(c)) + c).digest() for s in (sec1, sec2, sec3) for c in chunks(s)]
digest = hashlib.sha256(b'\x5a' + struct.pack('<I', len(ds)) + b''.join(ds)).digest()

ALG = 0x0103  # RSASSA-PKCS1-v1_5 with SHA2-256
cert_der = cert.public_bytes(serialization.Encoding.DER)
signed = lp(lp(struct.pack('<I', ALG) + lp(digest))) + lp(lp(cert_der)) + lp(b'')
sig = key.sign(signed, padding.PKCS1v15(), hashes.SHA256())
pub = key.public_key().public_bytes(serialization.Encoding.DER, serialization.PublicFormat.SubjectPublicKeyInfo)
signer = lp(signed) + lp(lp(struct.pack('<I', ALG) + lp(sig))) + lp(pub)
v2 = lp(lp(signer))
pair = struct.pack('<Q', 4 + len(v2)) + struct.pack('<I', 0x7109871a) + v2
size = len(pair) + 8 + 16
block = struct.pack('<Q', size) + pair + struct.pack('<Q', size) + b'APK Sig Block 42'
new_eocd = sec3[:16] + struct.pack('<I', cd_off + len(block)) + sec3[20:]
open(out, 'wb').write(sec1 + block + sec2 + new_eocd)
print('signed', out, len(sec1 + block + sec2 + new_eocd), 'bytes; cert sha256', cert.fingerprint(hashes.SHA256()).hex())
