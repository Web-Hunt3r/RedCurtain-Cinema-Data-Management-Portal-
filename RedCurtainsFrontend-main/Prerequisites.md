## Step 1: Install Prerequisites

### **1.1 Check Java Version** ⭐ **MISSING FROM MY PREVIOUS ANSWER**
```bash
java -version
```
**Required**:  JDK 17 (17.0.15) in The Project ✅

**If you don't have Java:**
- **Windows**: Download JDK 11+ from Oracle website 

### **1.2 Install Android Studio**
- Go to: https://developer.android.com/studio
- Download and install the latest version

### **1.3 Install Git** (if not already installed)
- **Windows**: Download from https://git-scm.com/

## Step 2: Configure Android SDK

### **2.1 Open Android Studio**
- Launch Android Studio
- Complete initial setup wizard if first time

### **2.2 Install Required SDK Components**
- Go to **Tools → SDK Manager**
- In **SDK Platforms** tab, install:
  - ✅ **Android 14.0 (API 36)** - Required (compileSdk = 36)
  - ✅ **Android 7.0 (API 24)** - Minimum required (minSdk = 24)
- In **SDK Tools** tab, ensure these are installed:
  - ✅ **Android SDK Build-Tools** (latest version)
  - ✅ **Android SDK Platform-Tools**
  - ✅ **Android Emulator**
  - ✅ **Android Virtual Device**

## Step 3: Clone and Open Project

### **3.1 Clone Repository**
```bash
# Open terminal/command prompt
git clone https://github.com/devxisha/RedCurtainsFrontend
cd RedCurt/RedCurtains
```

### **3.2 Open in Android Studio**
- Launch Android Studio
- Click **"Open"** or **File → Open**
- Navigate to and select the **RedCurtains** folder
- Click **"OK"**

### **3.3 Wait for Initial Setup**
- Android Studio will automatically sync Gradle files
- You'll see progress in the bottom status bar
- Wait for "Gradle sync finished" message

## Step 4: Create Android Virtual Device (AVD)

### **4.1 Open AVD Manager**
- Go to **Tools → AVD Manager**
- Click **"Create Virtual Device"**

### **4.2 Select Device**
- Choose **"Phone"** category
- Select any modern phone
- Click **"Next"**

### **4.3 Select System Image**
- Choose **"API 36"** (Android 14.0)
- If not downloaded, click **"Download"** next to it
- Wait for download to complete
- Click **"Next"**

### **4.4 Configure AVD**
- Give it a name 
- Keep default settings
- Click **"Finish"**

## Step 5: Run the Application

### **5.1 Start Virtual Device**
- In AVD Manager, click the **play button** next to your AVD
- Wait for Android emulator to start (may take 2-3 minutes first time)

### **5.2 Run the App**
- In Android Studio, click the **green play button** (▶️)
- Or use **Run → Run 'app'**
- Select your running AVD as target device
- Click **"OK"**

### **5.3 Wait for Build and Install**
- Android Studio will:
  - Build the project
  - Install APK on virtual device
  - Launch the app automatically

## Step 6: Verify Everything Works

### **6.1 App Should Launch**
- You should see the **Red Curtain Cinema App** sign-in screen
- The app should load without errors

### **6.2 Test Development Mode**
- In the sign-in screen, look for a **"Development Mode"** toggle
- Enable it to use dummy data for testing
- Try signing in with any email/password

## Troubleshooting Common Issues

### **Issue: Gradle Sync Failed**
- **Solution**: Check internet connection, restart Android Studio
- **Solution**: File → Invalidate Caches and Restart
- **Solution**: Verify Java version is JDK 11+ (`java -version`)

### **Issue: SDK Not Found**
- **Solution**: Go to SDK Manager and install missing SDK platforms
- **Solution**: Check that API 36 is installed

### **Issue: Build Errors**
- **Solution**: Build → Clean Project, then rebuild
- **Solution**: File → Sync Project with Gradle Files

### **Issue: AVD Won't Start**
- **Solution**: Enable virtualization in BIOS (Intel VT-x/AMD-V)
- **Solution**: Increase AVD memory in AVD Manager settings

### **Issue: App Crashes on Launch**
- **Solution**: Check logcat in Android Studio for error details
- **Solution**: Try running on a different API level

## Success Indicators
✅ Java version is JDK 17.0.15 (`java -version` shows correct version)  
✅ Android Studio opens project without errors  
✅ Gradle sync completes successfully  
✅ AVD starts and shows Android home screen  
✅ App builds and installs on AVD  
✅ App launches and shows sign-in screen  
✅ Development mode toggle works  

**You're ready to develop!** 🎉
test