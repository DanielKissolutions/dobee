"use client";

import { useState, useEffect } from "react";

// Types
interface Todo {
  id: string;
  title: string;
  completed: boolean;
  createdAt: string;
  estimateMinutes: number;
}

// Mock data for prototyping - organized by days
const mockTodosByDay: Record<string, Todo[]> = {
  "2024-01-15": [
    { id: "1", title: "Morning meditation", completed: true, createdAt: "2024-01-15T08:00:00Z", estimateMinutes: 15 },
    { id: "2", title: "Review project proposal", completed: false, createdAt: "2024-01-15T09:30:00Z", estimateMinutes: 45 },
    { id: "3", title: "Call with design team", completed: false, createdAt: "2024-01-15T14:00:00Z", estimateMinutes: 30 },
    { id: "4", title: "Prepare presentation slides", completed: false, createdAt: "2024-01-15T16:00:00Z", estimateMinutes: 90 },
    { id: "5", title: "Evening walk", completed: true, createdAt: "2024-01-15T18:30:00Z", estimateMinutes: 25 },
  ],
  "2024-01-16": [
    { id: "6", title: "Team standup meeting", completed: false, createdAt: "2024-01-16T09:00:00Z", estimateMinutes: 15 },
    { id: "7", title: "Code review session", completed: true, createdAt: "2024-01-16T10:30:00Z", estimateMinutes: 60 },
    { id: "8", title: "Lunch with colleagues", completed: false, createdAt: "2024-01-16T12:00:00Z", estimateMinutes: 45 },
    { id: "9", title: "Update documentation", completed: false, createdAt: "2024-01-16T15:00:00Z", estimateMinutes: 30 },
  ],
  "2024-01-17": [
    { id: "10", title: "Client presentation", completed: false, createdAt: "2024-01-17T10:00:00Z", estimateMinutes: 120 },
    { id: "11", title: "Grocery shopping", completed: false, createdAt: "2024-01-17T17:00:00Z", estimateMinutes: 40 },
    { id: "12", title: "Read industry articles", completed: true, createdAt: "2024-01-17T19:00:00Z", estimateMinutes: 20 },
  ],
};

export default function Home() {
  const [currentDate, setCurrentDate] = useState("2024-01-15");
  const [todos, setTodos] = useState(mockTodosByDay[currentDate] || []);
  const [newTodo, setNewTodo] = useState("");
  const [isBraindumpMode, setIsBraindumpMode] = useState(false);
  const [braindumpText, setBraindumpText] = useState("");

  // Keyboard shortcuts
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      // Ctrl/Cmd + Enter for quick task submission
      if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
        e.preventDefault();
        addTodo();
      }
      
      // Ctrl/Cmd + Shift + B for braindump mode
      if ((e.ctrlKey || e.metaKey) && e.shiftKey && e.key === 'b') {
        e.preventDefault();
        setIsBraindumpMode(!isBraindumpMode);
      }
      
      // Escape to exit braindump mode
      if (e.key === 'Escape' && isBraindumpMode) {
        setIsBraindumpMode(false);
        setBraindumpText("");
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [isBraindumpMode]);

  // Simulate AI estimation
  const simulateAIEstimation = (title: string): number => {
    const keywords = title.toLowerCase();
    
    // Simple keyword-based estimation
    if (keywords.includes('meeting') || keywords.includes('call')) return 30;
    if (keywords.includes('review') || keywords.includes('code')) return 45;
    if (keywords.includes('presentation') || keywords.includes('slides')) return 90;
    if (keywords.includes('documentation') || keywords.includes('update')) return 25;
    if (keywords.includes('shopping') || keywords.includes('grocery')) return 40;
    if (keywords.includes('walk') || keywords.includes('exercise')) return 20;
    if (keywords.includes('meditation') || keywords.includes('read')) return 15;
    if (keywords.includes('lunch') || keywords.includes('dinner')) return 60;
    
    // Default estimation based on length
    return Math.max(15, Math.min(120, title.length * 2));
  };

  const addTodo = () => {
    if (newTodo.trim()) {
      const todo: Todo = {
        id: Date.now().toString(),
        title: newTodo.trim(),
        completed: false,
        createdAt: new Date().toISOString(),
        estimateMinutes: simulateAIEstimation(newTodo.trim()),
      };
      setTodos([...todos, todo]);
      setNewTodo("");
    }
  };

  const addMultipleTodos = () => {
    if (braindumpText.trim()) {
      const lines = braindumpText.split('\n').filter(line => line.trim());
      const newTodos: Todo[] = lines.map((line, index) => ({
        id: (Date.now() + index).toString(),
        title: line.trim(),
        completed: false,
        createdAt: new Date().toISOString(),
        estimateMinutes: simulateAIEstimation(line.trim()),
      }));
      
      setTodos([...todos, ...newTodos]);
      setBraindumpText("");
      setIsBraindumpMode(false);
    }
  };

  const toggleTodo = (id: string) => {
    setTodos(todos.map((todo: Todo) => 
      todo.id === id ? { ...todo, completed: !todo.completed } : todo
    ));
  };

  const deleteTodo = (id: string) => {
    setTodos(todos.filter((todo: Todo) => todo.id !== id));
  };

  const navigateDay = (direction: 'prev' | 'next') => {
    const currentDateObj = new Date(currentDate);
    const newDateObj = new Date(currentDateObj);
    
    if (direction === 'prev') {
      newDateObj.setDate(currentDateObj.getDate() - 1);
    } else {
      newDateObj.setDate(currentDateObj.getDate() + 1);
    }
    
    const newDateString = newDateObj.toISOString().split('T')[0];
    setCurrentDate(newDateString);
    setTodos(mockTodosByDay[newDateString] || []);
  };

  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    const today = new Date();
    const yesterday = new Date(today);
    yesterday.setDate(today.getDate() - 1);
    const tomorrow = new Date(today);
    tomorrow.setDate(today.getDate() + 1);
    
    if (dateString === today.toISOString().split('T')[0]) {
      return "Today";
    } else if (dateString === yesterday.toISOString().split('T')[0]) {
      return "Yesterday";
    } else if (dateString === tomorrow.toISOString().split('T')[0]) {
      return "Tomorrow";
    } else {
      return date.toLocaleDateString('en-US', { 
        weekday: 'long', 
        month: 'short', 
        day: 'numeric' 
      });
    }
  };

  const completedCount = todos.filter((todo: Todo) => todo.completed).length;
  const totalCount = todos.length;

  return (
    <div 
      className="min-h-screen dark:from-slate-900 dark:to-slate-800" 
      style={{ 
        background: 'linear-gradient(to bottom right, #eff6ff, #e0e7ff)',
        minHeight: '100vh'
      }}
    >
      <div className="max-w-2xl mx-auto px-6 py-12">
        {/* Header */}
        <div className="text-center mb-12">
          <h1 className="text-4xl font-light mb-2" style={{ color: '#334155' }}>
            Dobee
          </h1>
          <p className="text-lg mb-8" style={{ color: '#64748b' }}>
            AI-powered task management
          </p>
          
          {/* Day Navigation */}
          <div className="flex items-center justify-center gap-4 mb-6">
            <button
              onClick={() => navigateDay('prev')}
              className="p-2 rounded-full bg-white border border-slate-200 hover:bg-slate-50 transition-colors duration-200 shadow-sm"
            >
              <svg className="w-5 h-5 text-slate-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
              </svg>
            </button>
            
            <div className="text-center">
              <h2 className="text-xl font-medium" style={{ color: '#334155' }}>
                {formatDate(currentDate)}
              </h2>
              <div className="text-sm" style={{ color: '#94a3b8' }}>
                {completedCount} of {totalCount} tasks completed
              </div>
            </div>
            
            <button
              onClick={() => navigateDay('next')}
              className="p-2 rounded-full bg-white border border-slate-200 hover:bg-slate-50 transition-colors duration-200 shadow-sm"
            >
              <svg className="w-5 h-5 text-slate-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
              </svg>
            </button>
          </div>
        </div>

        {/* Add Todo Form */}
        <div className="mb-8">
          {!isBraindumpMode ? (
            <div className="flex gap-3">
              <input
                type="text"
                value={newTodo}
                onChange={(e) => setNewTodo(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && addTodo()}
                placeholder="What needs to be done? (Ctrl+Enter to submit)"
                className="flex-1 px-4 py-3 bg-white border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent text-slate-700 placeholder-slate-400 shadow-sm"
              />
              <button
                onClick={addTodo}
                className="px-6 py-3 bg-blue-400 hover:bg-blue-500 text-white rounded-xl transition-colors duration-200 font-medium shadow-sm"
              >
                Add
              </button>
              <button
                onClick={() => setIsBraindumpMode(true)}
                className="px-4 py-3 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-xl transition-colors duration-200 font-medium shadow-sm"
                title="Braindump mode (Ctrl+Shift+B)"
              >
                Braindump
              </button>
            </div>
          ) : (
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <h3 className="text-lg font-medium" style={{ color: '#334155' }}>Braindump Mode</h3>
                <button
                  onClick={() => {
                    setIsBraindumpMode(false);
                    setBraindumpText("");
                  }}
                  className="text-sm text-slate-500 hover:text-slate-700"
                >
                  Cancel (Esc)
                </button>
              </div>
              <textarea
                value={braindumpText}
                onChange={(e) => setBraindumpText(e.target.value)}
                placeholder="Enter multiple tasks, one per line..."
                className="w-full px-4 py-3 bg-white border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-400 focus:border-transparent text-slate-700 placeholder-slate-400 shadow-sm resize-none"
                rows={4}
              />
              <div className="flex gap-3">
                <button
                  onClick={addMultipleTodos}
                  className="px-6 py-3 bg-blue-400 hover:bg-blue-500 text-white rounded-xl transition-colors duration-200 font-medium shadow-sm"
                >
                  Add All Tasks
                </button>
                <div className="text-sm text-slate-500 flex items-center">
                  AI will estimate time for each task automatically
                </div>
              </div>
            </div>
          )}
          
          {/* Keyboard Shortcuts Help */}
          <div className="mt-4 text-xs text-slate-400">
            <div className="flex gap-4">
              <span>Ctrl+Enter: Quick submit</span>
              <span>Ctrl+Shift+B: Braindump mode</span>
              <span>Esc: Cancel braindump</span>
            </div>
          </div>
        </div>

        {/* Todo List */}
        <div className="space-y-3">
          {todos.length === 0 ? (
            <div className="text-center py-12 text-slate-400 dark:text-slate-400">
              <div className="text-6xl mb-4">✨</div>
              <p className="text-lg">No tasks yet</p>
              <p className="text-sm">Add your first task above to get started</p>
            </div>
          ) : (
            todos.map((todo: Todo) => (
              <div
                key={todo.id}
                className={`group flex items-center gap-4 p-4 bg-white rounded-xl border border-slate-200 hover:shadow-sm transition-all duration-200 ${
                  todo.completed ? 'opacity-60' : ''
                }`}
              >
                <button
                  onClick={() => toggleTodo(todo.id)}
                  className={`w-6 h-6 rounded-full border-2 flex items-center justify-center transition-colors duration-200 ${
                    todo.completed
                      ? 'bg-green-400 border-green-400 text-white'
                      : 'border-slate-300 hover:border-green-400'
                  }`}
                >
                  {todo.completed && (
                    <svg className="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
                      <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                    </svg>
                  )}
                </button>
                
                <span
                  className={`flex-1 text-slate-700 transition-all duration-200 ${
                    todo.completed ? 'line-through text-slate-400' : ''
                  }`}
                >
                  {todo.title}
                </span>
                
                <span className="text-sm text-slate-500 px-2 py-1 bg-slate-100 rounded-md">
                  {todo.estimateMinutes}m
                </span>
                
                <button
                  onClick={() => deleteTodo(todo.id)}
                  className="opacity-0 group-hover:opacity-100 p-1 text-slate-400 hover:text-red-400 transition-all duration-200"
                >
                  <svg className="w-5 h-5" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clipRule="evenodd" />
                  </svg>
                </button>
              </div>
            ))
          )}
        </div>

        {/* Footer */}
        <div className="mt-12 text-center text-sm text-slate-400 dark:text-slate-500">
          <p>Focus on what matters most</p>
        </div>
      </div>
    </div>
  );
}
