# Todo Feature - BRD (Business Requirements Document)

This document will be the bridge between the business and the tech team.

## Overview
- A minimalistic, light-themed todo application interface that allows users to create, manage, and organize tasks by day
- Features day-based navigation with intuitive chevron controls for switching between different days
- Provides a calming, airy user experience with translucent elements and soft blue/indigo gradients

## Requirements
- **Todo Management**: Users can create, complete, and delete individual tasks
- **Day-based Organization**: Tasks are organized by specific days (Today, Yesterday, Tomorrow, or specific dates)
- **Day Navigation**: Users can navigate between days using left/right chevron buttons with light styling
- **Task Time Estimates**: Each task shows a mocked estimate (in minutes) displayed on the right side
- **Keyboard Shortcuts**: Users can quickly submit tasks using keyboard shortcuts without manual estimation
- **Multiple Task Creation**: Users can create multiple tasks at once through braindump functionality
- **AI Background Estimation**: AI automatically estimates task duration in the background without user input
- **Progress Tracking**: Each day displays completion statistics (X of Y tasks completed)
- **Visual Design**: Light, airy interface with blue/indigo gradients, translucent elements, and soft shadows (tasks default to light theme)
- **Responsive Layout**: Interface adapts to different screen sizes while maintaining visual consistency

### Detailed Behaviors
- **Adding Todos**: Users can type in the input field and press Enter or click "Add" button to create new tasks
- **Keyboard Shortcuts**: Users can use keyboard shortcuts to quickly submit tasks without manual time estimation
- **Multiple Task Input**: Users can enter multiple tasks at once through braindump functionality
- **AI Estimation**: When tasks are submitted, AI automatically estimates duration in the background
- **Completing Todos**: Users can click circular checkboxes to mark tasks as complete/incomplete
- **Deleting Todos**: Users can hover over tasks to reveal delete button (X icon)
- **Day Switching**: Users can click left/right chevron buttons (white background with light borders) to navigate between days
- **Estimates Display**: Tasks show time estimates on the right side as "Xm" in a light badge; new tasks default to 15m
- **Date Display**: Current day shows as "Today", "Yesterday", "Tomorrow", or formatted date (e.g., "Monday, Jan 15")
- **Empty State**: When no tasks exist for a day, shows encouraging message with sparkle emoji

### Acceptance Criteria
- [ ] Users can create new todos by typing and pressing Enter or clicking Add button
- [ ] Users can use keyboard shortcuts to quickly submit tasks
- [ ] Users can create multiple tasks at once through braindump functionality
- [ ] AI automatically estimates task duration when tasks are submitted
- [ ] Users can toggle todo completion status with circular checkboxes
- [ ] Users can delete todos by clicking the hover-revealed X button
- [ ] Navigation buttons use light styling (white background, light borders)
- [ ] Date display shows appropriate format (Today/Yesterday/Tomorrow/specific date)
- [ ] Progress counter updates correctly for each day
- [ ] Interface maintains light, airy design with translucent elements
- [ ] Each task displays a time estimate on the right side (e.g., "15m")
- [ ] New tasks default to 15m estimate
- [ ] All interactions work smoothly with proper transitions
- [ ] Empty state displays encouraging message when no tasks exist

## Decision log
- **UI Framework**: Using Tailwind CSS for styling with light blue/indigo color palette
- **State Management**: Client-side state management with React hooks for prototyping
- **Data Structure**: Mock data organized by date strings for day-based navigation
- **Navigation Pattern**: Chevron buttons for intuitive day switching
- **Visual Hierarchy**: Centered layout with generous whitespace for light, airy effect

## Notes
- Currently using mocked data for prototyping - no backend integration required
- Design prioritizes user experience and light, airy aesthetics over feature complexity
- Day-based organization sets foundation for future AI-powered scheduling features
- Interface should feel responsive and immediate for task management
- Color scheme should work well in both light and dark modes

## Technical design
- **Frontend**: Next.js with React hooks for state management
- **Styling**: Tailwind CSS with light blue/indigo gradient backgrounds, translucent elements, and soft shadows
- **Data Structure**: 
  - `mockTodosByDay` object with date strings as keys
  - Individual todo objects with id, title, completed, createdAt properties
- **State Management**: 
  - `currentDate` state for tracking selected day
  - `todos` state for current day's tasks
  - `newTodo` state for input field
- **Navigation Logic**: Date arithmetic for prev/next day calculation
- **Risks/Limitations**: 
  - Currently client-side only (no persistence)
  - Mock data limits testing of edge cases
  - No validation for date boundaries (can navigate infinitely)



