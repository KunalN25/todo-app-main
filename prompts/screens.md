## Screens and UI Behaviour
Create the following screens:

### 1. Main screen 
This is the screen that opens on app start. The title of this screen is Todos
The screen has two tabs: Pending and Completed Todos
The Pending tab should show pending todos 
The Completed tab should show completed todos

#### List of todos
Each todo is a card containing a radio button, and the todo title
The cards are shown as a list, so the user can view each todo item

For completed todos, the checkbox should be filled, and the title struckthrough

##### Behaviour
- Clicking on the checkbox should mark the todo as completed, and remove it from the pending list
- clicking on a todo card (outside the checkbox) should open the Add/Edit todo bottom sheet described below
- In the completed todo list, if user clicks on checkbox, it should move to pending

#### A floating 'plus' button
- This is a floating button, shaped as a circle with a plus symbol inside it.
- Clicking on the button opens Add/Edit todo bottom sheet described below


### 2. Add/Edit todo bottom sheet
- This contains an input field, and a button at the bottom.
- This bottom sheet functions serves two functions: add and edit todos
- Button is disabled on empty input value
- Button navigates back to main screen after successful creating
- There's a cross on top right of the bottom sheet that closes it. 



#### Add behaviour
- Input field value: empty
- Button text: Create

#### Edit behaviour
- The input field should contain the existing todo's title
- Button Text: Edit

## Data Handling
- Input field on the add/edit todo bottom sheet is for todo title only
- In the todo list, only todo title is visible
- Todo marked as complete should set todo.completed=true
- created at and updated at should be set
- for now, keep the description and completed at fields empty

## Error Handling
At every step, error should be shown as a toast message.
Ensure error handling at every step, no app crashes

## Theme
- Use Jetpack Compose with Material 3
- Use the default Material theme
- Try to use the basic components, customize only if needed
- Keep the UI visually minimal and platform-standard
- No animations beyond default Material behavior


## Things to remember
- Use a consistent theme across all screens
- Create additional functions in dao as per requirements
- Stick to the requirements, do not add anything extra, unless specified