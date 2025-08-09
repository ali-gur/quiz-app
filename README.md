# 📚 QuizApp - Modern Learning Platform

A beautiful, modern Android quiz application built with Java and Room database. Features a dark theme, emoji-based design, and comprehensive learning tools.

## ✨ Features

### 🎯 Core Functionality
- **Quiz Management**: Create, organize, and take quizzes from various decks
- **Folder Organization**: Organize decks into folders for better management
- **Progress Tracking**: Real-time statistics and progress monitoring
- **Streak System**: Track daily learning streaks to encourage consistent practice
- **Import/Export**: JSON-based deck import and export functionality

### 🎨 Modern Design
- **Dark Theme**: Beautiful dark blue-gray color scheme (no harsh black colors)
- **Emoji-Based UI**: Modern emoji icons instead of traditional drawable icons
- **Gradient Cards**: Beautiful gradient backgrounds with rounded corners
- **Full-Screen Layout**: No wasted space with top/bottom bars
- **Responsive Design**: Optimized for various screen sizes

### 📊 Statistics & Analytics
- **Real-time Streaks**: Calculates actual consecutive days of learning
- **Progress Overview**: Deck and question counts with visual stats
- **Recent Activity**: Shows last quiz sessions with scores and dates
- **Performance Tracking**: Success rates and learning patterns

## 📱 App Structure

### Main Screen
- **Personalized Greeting**: Time-based greetings (Good morning/afternoon/evening)
- **Motivational Quotes**: Dynamic quotes based on time of day
- **Stats Overview**: Current streak and last quiz score
- **Quick Actions**: Start new quiz or browse all decks
- **Progress Section**: Total decks and questions count
- **Recent Activity**: Last 3 quiz sessions with scores
- **Navigation**: Decks, Folders, and Stats buttons

### Key Activities
- **MainActivity**: Home screen with overview and quick actions
- **DeckListActivity**: Browse all available decks
- **FolderListActivity**: Manage folders and organize decks
- **DeckDetailsActivity**: View deck details and start quizzes
- **QuizConfigActivity**: Configure quiz settings
- **QuizActivity**: Take quizzes with multiple choice questions
- **QuizReviewActivity**: Review quiz results and answers
- **QuizResultsActivity**: View final results and statistics
- **StatisticsDashboardActivity**: Comprehensive learning analytics

## 🎨 Design Philosophy

### Color Scheme
- **Background**: `#151B26` - Beautiful dark blue-gray
- **Card Backgrounds**: `#1E1E2E` to `#2D2D44` gradients
- **Primary Buttons**: `#4299E1` to `#3182CE` blue gradients
- **Borders**: `#45475A` - Subtle gray borders
- **Text**: White and light gray for optimal contrast

### Emoji Integration
- **Navigation**: 📚 Decks, 📁 Folders, 📊 Stats
- **Actions**: 🎯 Start Quiz, 📚 Browse Decks
- **Stats**: 🔥 Streak, 📝 Last Score
- **UI Elements**: ⬅️ Back, 📥 Import, ➕ Add

### Modern Layout
- **No Rectangular Cards**: Gradient backgrounds with rounded corners
- **Full Screen Utilization**: No wasted space on bars
- **Clean Typography**: Large, bold headings with proper hierarchy
- **Consistent Spacing**: Professional padding and margins

## 📊 Database Schema

### Core Entities
- **Deck**: Quiz collections with name, description, and questions
- **MultipleChoiceQuestion**: Questions with options and correct answers
- **Folder**: Organizational containers for decks
- **QuizSession**: Records of quiz attempts with scores and timestamps
- **DeckFolder**: Many-to-many relationship between decks and folders

### Room Database
- **AppDatabase**: Main database class with all DAOs
- **DeckDao**: Deck CRUD operations
- **MultipleChoiceQuestionDao**: Question management
- **FolderDao**: Folder operations
- **QuizSessionDao**: Session tracking and analytics
- **DeckFolderDao**: Relationship management

## 🔧 Technical Features

### Architecture
- **MVVM Pattern**: Clean separation of concerns
- **Room Database**: Local data persistence
- **Repository Pattern**: Data access abstraction
- **ExecutorService**: Background processing
- **LiveData**: Reactive UI updates

### Key Components
- **QuizRepository**: Central data management
- **BaseActivity**: Common functionality for all activities
- **Custom Adapters**: ListView adapters for decks and folders
- **Modern Dialogs**: Consistent dialog styling
- **File I/O**: JSON import/export functionality

### Performance Optimizations
- **Background Processing**: Database operations on background threads
- **UI Thread Safety**: All UI updates on main thread
- **Efficient Queries**: Optimized database queries
- **Memory Management**: Proper resource cleanup

## 📈 Learning Analytics

### Streak Calculation
- **Daily Activity Tracking**: Monitors quiz sessions per day
- **Consecutive Day Logic**: Calculates actual learning streaks
- **Streak Reset**: Breaks streak if no activity today
- **Motivation System**: Encourages daily practice

### Progress Metrics
- **Deck Count**: Total number of available decks
- **Question Count**: Total questions across all decks
- **Success Rates**: Performance tracking per quiz
- **Recent Activity**: Last 3 quiz sessions with scores

## 🔄 Import/Export System

### JSON Format
```json
{
  "decks": [
    {
      "name": "Deck Name",
      "description": "Deck Description",
      "questions": [
        {
          "questionText": "Question text?",
          "correctAnswer": "Correct answer",
          "options": ["Option A", "Option B", "Option C", "Option D"],
          "difficulty": "easy|medium|hard",
          "timesSeen": 0,
          "timesCorrect": 0,
          "timesWrong": 0,
          "positiveStreak": 0,
          "negativeStreak": 0,
          "lastAnsweredAt": 0
        }
      ]
    }
  ]
}
```

### Import Features
- **File Selection**: Native Android file picker
- **JSON Parsing**: Robust error handling
- **Database Integration**: Automatic deck and question insertion
- **Progress Preservation**: Maintains learning statistics

## 🎯 User Experience

### Onboarding
1. **Welcome Screen**: Personalized greeting and motivational message
2. **Test Data**: Quick setup with sample decks
3. **Folder Creation**: Organize learning materials
4. **First Quiz**: Immediate engagement with learning

### Daily Usage
1. **Streak Check**: View current learning streak
2. **Quick Actions**: Start new quiz or browse decks
3. **Progress Review**: Check recent activity and statistics
4. **Learning Flow**: Seamless quiz taking experience

### Motivation Features
- **Streak System**: Gamified daily learning
- **Progress Visualization**: Clear progress indicators
- **Achievement Tracking**: Success rates and improvements
- **Personalized Content**: Time-based greetings and quotes

## 🛠️ Development

### Project Structure
```
app/
├── src/main/
│   ├── java/com/aligur/quizapp/
│   │   ├── data/           # Database entities and DAOs
│   │   ├── viewmodel/      # ViewModels and factories
│   │   └── *.java          # Activity classes
│   ├── res/
│   │   ├── drawable/       # Modern gradient backgrounds
│   │   ├── layout/         # XML layouts
│   │   └── values/         # Colors, strings, styles
│   └── AndroidManifest.xml
├── build.gradle            # Dependencies and configuration
└── README.md              # This file
```

### Key Dependencies
- **Room**: Local database persistence
- **LiveData**: Reactive data binding
- **ExecutorService**: Background processing
- **Material Design**: Modern UI components

### Code Style
- **Java**: Follow Android coding conventions
- **XML**: Consistent indentation and naming
- **Comments**: Clear documentation for complex logic
- **Error Handling**: Graceful error management

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
