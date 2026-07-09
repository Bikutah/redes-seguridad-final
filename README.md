# 🔐 Seguridad en Aplicaciones Móviles — OWASP Mobile Top 10 2024

Trabajo final de la materia **Redes y Seguridad**. Demostración práctica de las
diferencias entre una implementación **insegura** y una **segura** en la
comunicación entre una aplicación móvil y su backend, tomando como marco el
[OWASP Mobile Top 10 2024](https://owasp.org/www-project-mobile-top-10/).

---

## 📌 Idea del proyecto

El objetivo es mostrar, **con código funcionando**, cómo se ven en la práctica
tres de los riesgos más comunes en aplicaciones móviles y cómo se corrigen:

- **M5 – Insecure Communication:** tráfico HTTP plano vs. HTTPS/TLS, reforzado
  con **certificate pinning** en el cliente.
- **M3 – Insecure Authentication/Authorization:** JWT sin validar vs. JWT
  validado correctamente (firma, expiración, claims).
- **M1 – Improper Credential Usage:** manejo inseguro de tokens/credenciales vs.
  manejo correcto.
- **M9 – Insecure Data Storage:** token guardado en texto plano vs. almacenamiento
  cifrado del dispositivo (Keystore / Keychain).

La demo se apoya en dos "modos" (inseguro y seguro) que exponen exactamente los
mismos endpoints, pero uno con malas prácticas y otro con buenas. Un **toggle**
en la app móvil permite alternar entre ambos y evidenciar la diferencia en vivo,
incluyendo la inspección del tráfico de red.

---

## 🧱 Arquitectura

```
┌─────────────────────────────┐         ┌──────────────────────────────┐
│   App móvil (KMP + Compose)  │  HTTP/  │      Backend (FastAPI)       │
│                              │  HTTPS  │                              │
│  ┌────────────────────────┐  │ ──────► │  ┌────────────────────────┐  │
│  │  Toggle seguro/inseguro │  │         │  │  Router INSEGURO        │  │
│  └────────────────────────┘  │         │  │  /login-inseguro        │  │
│  ┌────────────────────────┐  │         │  │  /perfil-inseguro       │  │
│  │  Pantalla de login      │  │         │  └────────────────────────┘  │
│  ├────────────────────────┤  │         │  ┌────────────────────────┐  │
│  │  Pantalla de perfil     │  │         │  │  Router SEGURO          │  │
│  └────────────────────────┘  │         │  │  /login-seguro          │  │
│         Ktor Client          │         │  │  /perfil-seguro         │  │
└─────────────────────────────┘         │  └────────────────────────┘  │
                                         │        JWT (PyJWT)           │
                                         └──────────────────────────────┘
```

---

## 🛠️ Stack tecnológico

### Backend
- **Python 3.9+**
- **FastAPI** — framework web (documentación automática en `/docs`)
- **Uvicorn** — servidor ASGI (soporta HTTPS con certificado)
- **PyJWT** — generación y validación de tokens JWT
- **Pydantic** — validación de datos de entrada/salida (incluido con FastAPI)

### Cliente móvil
- **Kotlin Multiplatform (KMP)** + **Compose Multiplatform** — UI compartida
- **Ktor Client** — llamadas HTTP multiplataforma
- **Target principal:** Android · **Target opcional:** iOS

### Herramientas de evidencia
- **Wireshark** o **DevTools del navegador** — inspección de tráfico de red

---

## 📂 Estructura del repositorio

```
redes-seguridad-final/
├── .gitignore
├── README.md
├── backend/
│   ├── requirements.txt        # Dependencias de Python
│   ├── main.py                 # Punto de entrada de la API (FastAPI)
│   ├── venv/                   # Entorno virtual (NO se versiona)
│   ├── routers/
│   │   ├── inseguro.py         # Endpoints con malas prácticas
│   │   └── seguro.py           # Endpoints con buenas prácticas
│   └── certs/                  # Certificados self-signed (NO se versionan)
└── mobile/                     # Proyecto KMP + Compose (se agrega en Hito 3)
```

> ⚠️ El `venv/` y los certificados (`*.pem`, `*.key`) están excluidos por
> `.gitignore` y no se suben al repositorio.

---

## 🔑 Mapeo OWASP Mobile Top 10 2024

| Riesgo | En el proyecto | Cómo se muestra |
| --- | --- | --- |
| **M1 – Improper Credential Usage** | ✅ Demo | Token/credencial en texto plano vs. guardado correctamente |
| **M3 – Insecure Authentication/Authorization** | ✅ Demo | JWT sin validar firma/expiración vs. validado correctamente |
| **M5 – Insecure Communication** | ✅ Demo | HTTP plano vs. HTTPS/TLS (visible en captura de tráfico) + **certificate pinning** en el cliente |
| **M9 – Insecure Data Storage** | ✅ Demo | Token en texto plano vs. almacenamiento cifrado (EncryptedSharedPreferences / Keystore / Keychain) |
| M2 – Inadequate Supply Chain Security | 📖 Teoría | Dependencias de terceros; opcional `pip-audit` |
| M4 – Insufficient Input/Output Validation | 📖 Teoría | Validación/sanitización de inputs (Pydantic) |
| M6 – Inadequate Privacy Controls | 📖 Teoría | Minimización de datos personales |
| M7 – Insufficient Binary Protections | 📖 Teoría | Ofuscación, anti-tampering (ingeniería inversa) |
| M8 – Security Misconfiguration | 📖 Teoría | debug off, CORS restringido, headers de seguridad |
| M10 – Insufficient Cryptography | 📖 Teoría | Algoritmos y claves fuertes |

> **Nota:** OWASP mantiene listas separadas (web, mobile, API, LLM). La **Mobile
> Top 10 vigente es la de 2024**; la lista que se actualizó a inicios de 2026 es
> la **web**, que es un proyecto distinto. Como complemento del Top 10, OWASP
> ofrece **MASVS** (estándar de verificación) y **MASTG** (guía de testing).

---

## 🚀 Cómo correr el backend

### 1. Clonar el repositorio
```bash
git clone https://github.com/TU-USUARIO/redes-seguridad-final.git
cd redes-seguridad-final/backend
```

### 2. Crear y activar el entorno virtual

**En macOS / Linux:**
```bash
python3 -m venv venv
source venv/bin/activate
```

**En Windows (PowerShell):**
```powershell
python -m venv venv
.\venv\Scripts\activate.bat
```

### 3. Instalar dependencias
```bash
pip install -r requirements.txt
```

### 4. Levantar el servidor

**Modo inseguro (HTTP):**
```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

**Modo seguro (HTTPS con certificado self-signed):**
```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8443 \
  --ssl-keyfile certs/key.pem --ssl-certfile certs/cert.pem
```

### 5. Probar la API
Abrir en el navegador la documentación interactiva:
- HTTP: `http://localhost:8000/docs`
- HTTPS: `https://localhost:8443/docs`

---

## 🌐 Notas de red (para probar desde la app móvil)

| Origen | Cómo se accede al backend local |
| --- | --- |
| Emulador Android | `http://10.0.2.2:8000` (alias del host en el emulador) |
| Simulador iOS | `http://localhost:8000` (comparte red con la Mac) |
| Celular físico | `http://<IP-de-la-Mac-en-la-red>:8000` (ej: `192.168.1.42`) |

---

## 🗺️ Plan de trabajo (hitos)

- [ ] **Hito 1** — Backend base inseguro (`/login-inseguro`, `/perfil-inseguro`)
- [ ] **Hito 2** — Backend seguro (`/login-seguro`, `/perfil-seguro`, HTTPS)
- [ ] **Hito 3** — Setup del cliente KMP + Compose (target Android)
- [ ] **Hito 4** — Lógica seguro/inseguro en el cliente (toggle, almacenamiento seguro del token M9, certificate pinning)
- [ ] **Hito 5** — Evidencia: captura de tráfico + screenshots
- [ ] **Hito 6** — Teoría + PowerPoint
- [ ] **Hito 7** — Estudio y ensayo de la presentación

---

## 👤 Autor

Víctor Cretton — Trabajo final de Redes y Seguridad, 2026.

## ⚠️ Aviso

Este proyecto contiene **código deliberadamente inseguro** con fines educativos.
Los endpoints y prácticas marcadas como "inseguras" **no deben usarse en
producción**. Su único propósito es demostrar vulnerabilidades y sus
correcciones en un contexto académico.
