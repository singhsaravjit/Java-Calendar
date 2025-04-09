# Calendar Application

This Calendar Application is an interactive tool for managing both single and recurring events, now featuring a modern Swing-based graphical user interface (GUI) in addition to its original text-based mode. The application uses a Model‑View‑Controller (MVC) design pattern and supports multiple calendars with time zone.

## 1. Project Overview

- **AbstractCalendar:**  
  An abstract base class that holds core event logic for adding, editing, and printing events.

- **Calendar:**  
  The original calendar class that provides basic single‑calendar functionality without advanced time zone support.

- **CalendarWithTimeZone:**  
  An enhanced calendar class extending AbstractCalendar that adds time zone awareness. Multiple calendars can coexist, each identified by its unique time zone.

- **ICalendarManager & CalendarManager:**  
  Manage the creation, editing, and selection of active calendars. They also handle cross‑calendar operations, such as copying events between calendars with automatic time zone adjustment.

- **IExporter & CSVExporter, IImporter & CSVImporter:**  
  Interfaces and concrete classes for exporting and importing calendar data. CSVExporter and CSVImporter allow users to export calendar events to CSV and import from CSV without changing the core code, facilitating future additions of formats (e.g., JSON, ICS).

- **IFeatures & CalendarFeaturesImpl:**  
  A new controller interface and its implementation that serve as the bridge between the Swing GUI (view) and the model. The Swing view sends user inputs to the CalendarFeaturesImpl which then interacts with the model. This design keeps the model unchanged while improving the overall architecture.

- **DTOs:**  
  Data Transfer Objects (DTOs) are used for robust handling of data between the view and the controller. They provide a clear contract for data exchange and simplify data processing.

- **Util Package:**  
  A utility package (with a constants file) supports common functions and holds constants used throughout the application.

- **Command Pattern in Controller:**  
  Each command (such as create, edit, copy, import, etc.) is handled by a dedicated handler implementing `ICommandHandler`. This increases modularity and keeps changes isolated in the controller.

## 2. Key Features

### 2.1. Multiple Calendars with Time Zones
- **Calendar Creation:** Create and edit calendars, each with its own time zone.
- **Active Calendar Switching:** Easily select an active calendar via the new Swing GUI’s dropdown menu.

### 2.2. Event Creation
- **Single Events:**  
  Define start/end times (or mark as an all-day event) while enforcing conflict checks.

- **Recurring Events:**  
  Specify recurrence on particular weekdays. You can limit a series either by a set number of occurrences ("for") or by an end date ("until").

### 2.3. Event Editing
- **Single-Event Edit:**  
  Edit an event by providing its name, exact start/end times, and a new property value.

- **Bulk Event Edit:**  
  Update multiple events sharing the same name.

- **Recurring Events:**  
  Edit recurring event properties such as "repeats", "for", or "until". Changes are validated to ensure no conflicts occur.

### 2.4. Copying Events
- **Single & Multiple Copying:**  
  Copy individual events or groups of events from one date or between dates.
- **Time Zone Adjustment:**  
  Event times are automatically adjusted based on the source and target calendars’ time zones. Conflict checks prevent copying when necessary.

### 2.5. Display, Export, and Import
- **Display:**  
  Print a list of events for a specific date or date-time range in a clear, text-based format.
  
- **Swing Calendar View:**  
  A modern GUI that displays a monthly view of events, with visual cues:
  - **Today’s Date:** Highlighted distinctly.
  - **Weekends:** Shown in a different color (e.g., light blue).
  - **US Holidays:** Marked with a unique color (e.g., red) and a label.
  - **Stacked Events:** If too many events occur on the same day, a "+ more" indicator appears.
  
- **Export to CSV:**  
  Users can export calendar events to a CSV file using CSVExporter.

- **Import from CSV:**  
  Users can import events from a CSV file using CSVImporter.

### 2.6. Status Checking
- **Busy/Available:**  
  Quickly determine if a specific date or time slot is busy or free.

## 3. Design Changes & Justifications

- **MVC and SOLID Principles:**
  - **Single Responsibility:** Each class handles one specific aspect (e.g., CalendarManager handles calendars).
  - **Open/Closed:** New features (such as new export/import formats or GUI enhancements) can be added without modifying existing code.
  - **Liskov Substitution, Interface Segregation & Dependency Inversion:** The system is built around abstractions (interfaces like ICalendarManager and IFeatures), ensuring modular and flexible design.

- **New IFeatures & CalendarFeaturesImpl:**
  A new interface and its implementation serve as the mediator between the Swing GUI and the model. This decoupling allows the Swing view to send user inputs to the controller without altering the model's behavior.

- **DTOs for Data Handling:**
  Using Data Transfer Objects simplifies the communication between the view and controller, ensuring that data is exchanged consistently and clearly.

- **Util Package:**
  Common functions and constants are maintained in a separate utility package, reducing code duplication and improving clarity.

- **UI Enhancements:**
  The Swing GUI now features:
  - Clear navigation and calendar switching.
  - Colored indicators for weekends and US holidays.
  - Stacked event displays with a “+ more” label when too many events exist on the same day.
  
- **Command Pattern in Controller:**
  Each user command is managed by a dedicated handler, increasing modularity and allowing easy addition or modification of features.

## 4. Running the Program

The application supports three different modes when run from the JAR file:

1. **Headless Mode:**
   java -jar Assignment6.jar --mode headless path-of-script-file

   Note: To run the headless mode smoothly, please keep the script file at same location as your jar file.
3. **Interactive Mode:**
   java -jar Assignment6.jar --mode interactive
4. **GUI Mode:**
   java -jar Assignment6.jar

## 5. Features: What Works & Known Limitations

### 5.1. Working Features
- **Event Management:**  
  Create and edit both single and recurring events with robust conflict checks. Recurring event properties (e.g., "repeats", "for", "until") are editable.

- **Multi-Calendar & Time Zone Support:**  
  Support for multiple calendars, each with its own time zone. When copying events between calendars, the event times are automatically adjusted.

- **Display & Export/Import:**  
  Both console and Swing GUI views are available. The application can export events to CSV and import events from CSV.

- **Status Checking:**  
  Quickly displays whether a specific time slot is busy or free.

- **New Swing GUI Features:**  
  The GUI provides a modern monthly view with colored indicators for today, weekends, and US holidays, and it handles stacked events with a "+ more" indicator.

- **Import Feature:**  
  In addition to exporting, the application can now import a calendar from CSV.

### 5.2. Known Limitations
- **Event Deletion:**  
  There is currently no command to delete events.

- **Daylight Saving Time:**  
  While basic time zone handling is supported, complex DST transitions may not be fully accurate.

- **Additional GUI Enhancements:**  
  Future improvements may include drag-and-drop event scheduling or reminder functionality.

## 6. Team Contributions

- **Member A:**  
  Developed the core calendar classes (`AbstractCalendar`, `CalendarWithTimeZone`) and implemented multi-calendar/time zone features.  
  Also worked on the implementation of the new interface `IFeatures` and its concrete class `CalendarFeaturesImpl`, which acts as the bridge between the Swing view and the model.

- **Member B:**  
  Created `CalendarManager` and implemented the command pattern in the controller.  
  Developed the export mechanism (`IExporter`/`CSVExporter`) and also introduced the new importer package (`IImporter`/`CSVImporter`) where new functionality was added.  
  Furthermore, contributed to command processing for import operations (e.g., in `ImportCommandHandler`).

- **Both Members:**  
  Collaboratively designed and implemented test cases, integrated the new Swing GUI, and produced comprehensive documentation.


## 7. Future Improvements

- **GUI Enhancements:**  
  Refine the Swing GUI further by adding drag-and-drop scheduling and more dynamic event displays.

- **Extended Import/Export Formats:**  
  Add support for additional file formats (e.g., JSON, ICS) by creating new exporter/importer classes.

- **Event Deletion & Reminders:**  
  Implement features for event deletion and reminders.

- **Event copies between calendars in GUI:**  
  Copy events between two calendars is supported in Interactive and Headless mode. We can add this copy feature in GUI mode to make it more user-friendly.

- **Improved DST Handling:**  
  Enhance time zone management to robustly handle complex Daylight Saving Time transitions.

## 8. Environment and Dependencies

- **Development Environment:**  
  The project was developed and tested on Java 11. Java 11 or later is recommended.

- **Testing Framework:**  
  Unit and integration tests were implemented using JUnit 4.

- **Dependencies:**  
  The project relies only on standard Java libraries and JUnit, with no additional external dependencies.

If you have any questions or need further assistance, please feel free to contact us. We hope this documentation provides sufficient detail for your review.
