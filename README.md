## 🚀 Features

- 🎤 Send live microphone audio
- 📥 Receive audio on another device
- 🌐 Works over same WiFi network
- 🔐 Runtime microphone permission handling
- 🎨 Material 3 UI

---

## 📱 Requirements

- Android Studio (latest recommended)
- Minimum SDK: 21+
- Two Android devices (or one emulator + one device)
- Both devices connected to the same WiFi network

---

## ⚠️ Important Notes

- Both devices must be on the same WiFi
- Firewall should not block the connection
- App requests microphone permission at runtime
- Works only on local network (not over internet)
- Not work from physical device to emulator because it is isolated in a virtual subnet.
- Work fine from emulator to physical device.

---

## ▶️ How to Run the App

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/yourusername/yourrepo.git
```

> Or download the ZIP and open it in Android Studio.

### 2️⃣ Open in Android Studio

1. Open Android Studio
2. Click **Open**
3. Select the project folder
4. Let Gradle sync finish

### 3️⃣ Build the Project

Go to **Build → Make Project**

### 4️⃣ Run on Two Devices

You need:

| Role     | Device   |
|----------|----------|
| Sender   | Device A |
| Receiver | Device B |
