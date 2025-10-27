# 💊 medicine-intaker-java

A comprehensive Java-based desktop application designed to help patients (especially elderly) manage their medication schedules, track doses, and maintain medication compliance.

## 🎯 Problem & Solution

**Problem**: Many patients, especially elderly individuals, forget to take their medicines on time, leading to poor medication compliance and potential health risks.

**Solution**: A user-friendly desktop application that provides:

- Medicine scheduling with customizable reminders
- Progress tracking for taken/missed doses
- Comprehensive reporting for healthcare providers
- Local data storage with optional cloud sync capabilities

## ✨ Features

### Core Functionality

- **Medicine Management**: Add, edit, and delete medicines with detailed information
- **Smart Scheduling**: Flexible scheduling system with multiple daily time slots
- **Dose Tracking**: Track taken, missed, and scheduled doses
- **Progress Monitoring**: Real-time dashboard with medication statistics
- **Compliance Reporting**: Generate detailed reports for healthcare providers

### User Experience

- **Modern UI**: Clean, intuitive interface designed for all age groups
- **Customizable Reminders**: Configurable notification settings
- **Data Export**: Export medication history and compliance reports
- **Responsive Design**: Adapts to different screen sizes and preferences

## 🛠️ Technology Stack

- **Frontend**: JavaFX 17+ with FXML
- **Backend**: Java 17+
- **Database**: SQLite (local storage)
- **Build Tool**: Maven
- **Dependencies**:
  - JavaFX Controls, FXML, Graphics
  - SQLite JDBC Driver (3.42.0.0)
  - Jackson for JSON processing
  - ControlsFX for enhanced UI components
  - SLF4J for logging

## 📋 Prerequisites

To run this application on **any Windows machine**, you need:

1. **Java 17 or higher** installed (JDK or JRE)
   - Download from: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
   - Verify installation: `java -version` (should show version 17+)

2. **JavaFX SDK 21+** (for GUI support)
   - Download from: [JavaFX Downloads](https://gluonhq.com/products/javafx/)
   - Extract to a location like `C:\javafx-sdk-25` or `C:\javafx-sdk-21`

3. **(Optional) Maven 3.6+** (only needed if you want to rebuild from source)

## 🚀 Quick Start - Run on Any Windows Machine

### Method 1: Using the Provided Run Script (Easiest)

1. **Download/Copy the project folder** to your machine

2. **Install Java 17+** if not already installed

3. **Download and extract JavaFX SDK** to `C:\javafx-sdk-25` (or any location)

4. **Edit `run-gui.bat`** in the project root:
   - Open `run-gui.bat` in Notepad
   - Update the `JAVAFX_PATH` line to point to your JavaFX SDK location
   ```batch
   set JAVAFX_PATH=C:\javafx-sdk-25\lib
   ```

5. **Double-click `run-gui.bat`** to start the application!

### Method 2: Manual Command (PowerShell)

If you prefer to run manually or customize the command:

```powershell
java --module-path "C:\javafx-sdk-25\lib" --add-modules javafx.controls,javafx.fxml `
  -cp "target\classes;lib\*" com.medicinereminder.Main
```

**Note**: Replace `C:\javafx-sdk-25\lib` with your actual JavaFX SDK path.

### Method 3: Using Maven (For Developers)

If you have Maven installed and want to rebuild/run from source:

```bash
# Build the project
mvn clean compile

# Run the application
mvn javafx:run

# Package as JAR
mvn clean package
```

## 📦 Distribution - Copy to Another Machine

To run this app on another Windows computer:

### Option A: Copy Everything (Simplest)

1. **Copy the entire project folder** to the target machine
2. **Install Java 17+** on the target machine
3. **Copy your JavaFX SDK folder** (e.g., `C:\javafx-sdk-25`) to the target machine at the same location
4. **Run `run-gui.bat`** (after updating the JavaFX path if needed)

### Option B: Minimal Distribution (Recommended)

1. **Create a `lib` folder** and copy all required JARs:
   ```powershell
   mkdir lib
   # Copy dependencies from your Maven repository:
   copy $env:USERPROFILE\.m2\repository\org\xerial\sqlite-jdbc\3.42.0.0\sqlite-jdbc-3.42.0.0.jar lib\
   copy $env:USERPROFILE\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.15.2\jackson-databind-2.15.2.jar lib\
   copy $env:USERPROFILE\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.15.2\jackson-core-2.15.2.jar lib\
   copy $env:USERPROFILE\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.15.2\jackson-annotations-2.15.2.jar lib\
   copy $env:USERPROFILE\.m2\repository\org\controlsfx\controlsfx\11.1.2\controlsfx-11.1.2.jar lib\
   copy $env:USERPROFILE\.m2\repository\org\slf4j\slf4j-simple\2.0.7\slf4j-simple-2.0.7.jar lib\
   copy $env:USERPROFILE\.m2\repository\org\slf4j\slf4j-api\2.0.7\slf4j-api-2.0.7.jar lib\
   ```

2. **Copy the following to target machine**:
   - `target/classes/` folder (compiled app)
   - `lib/` folder (all dependencies)
   - JavaFX SDK folder (e.g., `javafx-sdk-25`)
   - `run-gui.bat` (run script)

3. **On target machine**: Just double-click `run-gui.bat`

### Option C: Bundle JavaFX (Most Portable)

1. **Include JavaFX with your app**:
   - Copy your `javafx-sdk-25` folder into the project root
   - Update `run-gui.bat` to use relative path:
   ```batch
   set JAVAFX_PATH=%~dp0javafx-sdk-25\lib
   ```

2. **Copy entire folder** to target machine - no JavaFX installation needed!

## 🔧 Troubleshooting

### "java is not recognized..."
- **Solution**: Install Java 17+ and ensure it's on your PATH, or use the full path to java.exe in the run script

### "Error: JavaFX runtime components are missing"
- **Solution**: Ensure `--module-path` points to the correct JavaFX SDK `lib` folder
- Verify the JavaFX SDK is properly extracted (should contain `.jar` and `.dll` files)

### "No suitable driver found for jdbc:sqlite"
- **Solution**: Ensure `sqlite-jdbc-3.42.0.0.jar` is in the `lib/` folder or on the classpath
- If using the long command, verify the path to sqlite-jdbc JAR is correct

### "Could not find or load main class"
- **Solution**: Ensure `target/classes` folder exists and contains the compiled `.class` files
- Run `mvn clean compile` to rebuild if needed

### "Cannot invoke java.sql.Connection.prepareStatement"
- **Solution**: This means the SQLite driver wasn't loaded. Check that:
  - The SQLite JDBC JAR is on the classpath
  - The database file path is writable

### JavaFX Version Mismatch
- **Solution**: Use JavaFX SDK version 21 or 25 (compatible with your Java version)
- If you have Java 17, use JavaFX 17+
- If you have Java 21+, use JavaFX 21+

## 📂 Project Structure

```
MedicineReminderApp/
├── src/
│   ├── main/
│   │   ├── java/com/medicinereminder/
│   │   │   ├── controller/          # UI Controllers
│   │   │   ├── database/            # Database management
│   │   │   ├── model/               # Data models
│   │   │   ├── ConsoleApp.java     # Console version
│   │   │   └── Main.java           # GUI entry point
│   │   └── resources/
│   │       ├── css/                 # Stylesheets
│   │       ├── fxml/                # UI layouts
│   │       └── images/              # Application images
│   └── test/                        # Unit tests
├── target/classes/                  # Compiled application
├── lib/                            # Runtime dependencies (you create this)
├── javafx-sdk-25/                  # JavaFX SDK (optional to bundle)
├── pom.xml                         # Maven configuration
├── run-gui.bat                     # Windows run script
└── README.md                       # This file
```


## 📱 Usage Guide

### Adding a New Medicine

1. Click the "Medicines" tab
2. Click "+ Add New Medicine" button
3. Fill in the required information:
   - Medicine name and description
   - Dosage information
   - Frequency (once daily, twice daily, etc.)
   - Daily schedule times
   - Special instructions
   - Doctor and pharmacy information
4. Click "Add Medicine"

### Managing Your Schedule

- **Dashboard Tab**: View overview of active medicines and today's schedule
- **Schedule Tab**: See detailed daily and upcoming medication schedules
- **Medicines Tab**: Manage your medicine list and settings

### Tracking Doses

- Mark doses as taken when you take your medication
- View missed doses and compliance statistics
- Add notes to individual doses if needed

### Generating Reports

- **Reports Tab**: Generate weekly/monthly compliance reports
- Export data for healthcare providers
- Track your medication adherence over time

## 🧪 Testing

Run the test suite (requires Maven):

```bash
mvn test
```

## 📊 Future Enhancements

### Phase 2: Advanced Features

- [ ] Cloud synchronization with Firebase
- [ ] Mobile companion app
- [ ] Advanced analytics and insights
- [ ] Integration with healthcare systems

### Phase 3: Smart Features

- [ ] AI-powered medication recommendations
- [ ] Voice reminders and commands
- [ ] Barcode scanning for medications
- [ ] Family member notifications

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

If you encounter any issues or have questions:

1. Check the [Issues](https://github.com/pradeepan-ramesh-8/medicine-intaker-java/issues) page
2. Create a new issue with detailed information
3. Contact the development team

## 🙏 Acknowledgments

- JavaFX team for the excellent UI framework
- SQLite developers for reliable local database
- Open source community for various dependencies
- Healthcare professionals for domain expertise and feedback

---

**Note**: This application is designed to assist with medication management but should not replace professional medical advice. Always consult with healthcare providers regarding medication schedules and dosages.


