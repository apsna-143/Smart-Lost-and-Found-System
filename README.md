# Smart Lost and Found Matching System

A JavaFX-based desktop application that helps users report lost and found items and automatically identifies potential matches using a text-similarity matching algorithm.

## About the Project

The Smart Lost and Found Matching System is designed to simplify the process of recovering misplaced belongings. Users can submit details about lost or found items, view possible matches, and manage item records through an easy-to-use graphical interface.

The application uses Java file handling and CSV files to store records locally, without requiring a database.

## Features

- **Report Lost Items:** Submit details of missing belongings.
- **Report Found Items:** Register items that have been discovered.
- **Automatic Matching:** Compare lost and found records using text similarity.
- **Match Categories:** Identify Strong, Possible, and Low matches.
- **View Matches:** Search and filter potential matches.
- **Manage Items:** View, search, filter, and delete item records.
- **Dashboard:** View item statistics and matching information.
- **Local Data Storage:** Store records using CSV files.
- **User-Friendly Interface:** Clean and scrollable JavaFX interface.

## Technologies Used

- Java 21
- JavaFX
- File Handling
- CSV Data Storage
- Object-Oriented Programming
- Text Similarity Algorithm

## Project Structure

```text
SmartLostAndFound/
│
├── Main.java
├── Dashboard.java
├── LostItem.java
├── FoundItem.java
├── LostItemForm.java
├── FoundItemForm.java
├── MatchingEngine.java
├── MatchesView.java
├── ManageItemsView.java
├── FileHandler.java
├── .gitignore
└── data/
    ├── lost_items.csv
    └── found_items.csv
```

*Note: CSV files are generated and maintained locally by the application and are excluded from this repository to protect personal data.*

## Requirements

- Java Development Kit (JDK) 21
- JavaFX SDK
- Visual Studio Code or another Java IDE

## How to Run

### 1. Clone the Repository

```bash
git clone https://github.com/apsna-143/Smart-Lost-and-Found-System.git
```

### 2. Open the Project Folder

```bash
cd Smart-Lost-and-Found-System
```

### 3. Compile the Project

Update the JavaFX SDK path if it differs on your computer.

```powershell
javac --module-path "C:\javafx-sdk-27.0.1.1\lib" --add-modules javafx.controls Main.java LostItem.java FoundItem.java FileHandler.java MatchingEngine.java Dashboard.java LostItemForm.java FoundItemForm.java MatchesView.java ManageItemsView.java
```

### 4. Run the Application

```powershell
java --module-path "C:\javafx-sdk-27.0.1.1\lib" --add-modules javafx.controls Main
```

## How It Works

1. Users report lost or found items.
2. Item information is saved in local CSV files.
3. The matching engine compares item details.
4. Similarity scores are calculated using item information.
5. Potential matches are categorized as Strong, Possible, or Low.
6. Users can review matches and manage item records.

## Future Enhancements

- Image-based item recognition.
- Email or notification alerts for potential matches.
- Improved matching using machine learning.
- User authentication and role-based access.
- Web or mobile application support.

## Author

**Dhulipala Aparna**

## License

This project is developed for academic and educational purposes.