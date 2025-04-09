# Calendar Application – How to Use the GUI

This file explains how to use the Calendar Application's graphical interface. Follow the steps below to get started with each function. Screenshots has been added for each step for better User experience.

---

## Getting Started

- **To Run the Application in GUI Mode:**
  - Open a command line and type:
    
    ```sh
    java -jar Assignment6.jar
    ```
  - The graphical calendar will appear.
  - *Screenshot:*
    
   ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/73872685-08f9-406b-985c-a6f62bc62c93)


---

## How to Use the Main Features

### 1. Creating a New Calendar

- **Steps to Create a Calendar:**
  - Click on the **Calendar** menu from the top.
  - Choose **New Calendar**.
  - A dialog box will open. Enter:
    - **Calendar Name:** Write the name of your calendar.
    - **Timezone:** Pick your timezone from the list.
  - Click **Submit**.
  - *Screenshot:*

     ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/f2cdb423-67cc-4ed0-b8b1-d7163689e0d4)

    Note: If the required field (calendar name) not entered and tried to create the calendar, it will throw the validation message.

    - *Screenshot:*
   
    ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/8df7c754-8e1d-430b-a9e0-aafc305b52c3)


### 2. Switching Calendars

- **How to Change the Active Calendar:**
  - Look at the top-right of the window for the "Switch Calendar" dropdown.
  - Click the dropdown and pick a calendar from the list.
  - The name of the active calendar will update.
  - *Screenshot:*
    
    ![Screenshot (107)](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/ffcd6ba8-1734-45a5-b13f-540b45350bc6)


### 3. Creating a New Event

- **How to Create an Event:**
  - On the calendar view, click on the day you want to add an event.
  - A dialog box titled "Create New Event on [Date]" will open.
  - Fill in these fields:
    - **Event Name:** The title of your event.
    - **Start DateTime & End DateTime:** Check or change the times.
    - **Description & Location:** Add details (optional).
    - **Private:** Check this if the event is private.
  - **Recurring Options (if needed):**
    - Tick the **Recurring** box.
    - Select one or more days (M, T, W, etc.).
    - Choose either:
      - **For times:** Type how many times it should happen.
      - **Until date:** Set an end date for the series.
  - Click **Submit**.
  - *Screenshot:*  

    ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/dfa36774-b116-4e75-8640-cb7eb4481abf)

    Note: After creating the event, the calendar view will looks like this.
    
    ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/283907e7-498a-4a7c-bd85-0d6b015960f4)

    Note: If the required field (event name) not entered and tried to create the event, it will throw the validation message.

    ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/5003a8e6-5d6f-46eb-80cc-b2754512f4cc)


### 4. Editing an Event

- **Editing a Single Event:**
  - Click a day with an event.
  - In the popup, choose **Edit Event**.
  - Change the event details (name, times, etc.).
  - Click **Submit** to save.
  - *Screenshot:*  

  ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/ae752425-fc6f-46f0-a382-b017734c2e2c)


- **Editing Multiple Events:**
  - Choose **Edit Multiple Events** from the **Event** menu.
  - In the dialog, enter the event name, select the property to change, and give the new value.
  - You can also include a "from" date if you want to change only later events.
  - Click **Submit**.
  - *Screenshot:*
    
  ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/8960de70-87a8-4e10-9b70-2907193ca5bd)

  Note: If the required field (event name and property to change) not entered and tried to edit the event, it will throw the validation message.

  ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/c745d432-ea0f-442b-bea2-23d550eb3b58)



### 5. Exporting and Importing Calendars

- **To Export a Calendar:**
  - Open the **File** menu and click **Export Calendar**.
  - Type in a file name (if you do not add ".csv", it will be added automatically).
  - Click **Save**.
  - *Screenshot:*
    
    ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/99dd016c-ccef-4ae1-89c5-1c8d99e08b17)


- **To Import a Calendar:**
  - Open the **File** menu and click **Import Calendar**.
  - Choose a CSV file from your computer.
  - Click **Open** to load your calendar.
  - *Screenshot:*  
    ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/36fdc904-e8e7-4d5a-b413-9ad728e54471)

    Once the events successfully imported:

    ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/e5988984-eb8d-4b81-8268-7bc4134fbedc)

    Calendar view:

    ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/3e4d3998-1a10-4c6e-9b8b-f717544a38c1)

### 6. Edit Calendar

- **To Edit a Calendar:**
  - Open the **Calendar** menu and click **Edit Calendar**.
  - A dialog box will open. Enter:
    - **Calendar Name:** Write the name of your calendar you wanted to edit.
      - **The Active Calendar name will be displayed by default, you can change and enter any calendar name of your choice**
    - **Property to Edit:** You can edit the name or timezone of the calendar.
    - **New Value:** Enter the new value which you want to set for that property.
  - Click **Submit**.
  - *Screenshot:*

  ![image](https://github.khoury.northeastern.edu/dineshbachchani/Assignment6/assets/19604/88089cf0-bf81-40bf-a2cc-0f694c1cfffc)

---

## Additional Notes

- **Visual Improvements:**
  - The monthly calendar highlights today's date, weekends (with different colors), and US holidays.
  - If there are many events on one day, a "+ more" label appears to show that more events exist.

- **User-Friendly Design:**
  - All dialogs have a consistent and simple layout.
  - The design makes it easy for users to create, edit, copy, export, and import events and calendars.

---
