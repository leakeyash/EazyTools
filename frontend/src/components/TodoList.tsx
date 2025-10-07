import React, { useState, useEffect } from 'react';
import type { Todo } from '../types/Todo';
import { todoApi } from '../services/todoApi';
import './TodoList.css';

export const TodoList: React.FC = () => {
    const [todos, setTodos] = useState<Todo[]>([]);
    const [newTodoTitle, setNewTodoTitle] = useState('');
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        loadTodos();
    }, []);

    const renderContent = () => {
        if (loading) {
            return (
                <div className="empty-state">
                    <div className="empty-state-icon">⌛</div>
                    <div className="empty-state-text">Loading your todos...</div>
                </div>
            );
        }

        if (error) {
            return (
                <div className="empty-state">
                    <div className="empty-state-icon">❌</div>
                    <div className="empty-state-text">{error}</div>
                    <button onClick={loadTodos} className="retry-button">Try Again</button>
                </div>
            );
        }

        if (todos.length === 0) {
            return (
                <div className="empty-state">
                    <div className="empty-state-icon">📝</div>
                    <div className="empty-state-text">Your todo list is empty</div>
                    <p className="empty-state-description">Add your first task using the form above!</p>
                </div>
            );
        }

        return (
            <ul className="todo-items">
                {todos.map(todo => (
                    <li key={todo.id} className={`todo-item ${todo.completed ? 'completed' : ''}`}>
                        <input
                            type="checkbox"
                            checked={todo.completed}
                            onChange={() => toggleTodo(todo)}
                        />
                        <span>{todo.title}</span>
                        <button onClick={() => todo.id && deleteTodo(todo.id)}>Delete</button>
                    </li>
                ))}
            </ul>
        );
    };

    const loadTodos = async () => {
        try {
            setLoading(true);
            setError(null);
            const data = await todoApi.getAll();
            setTodos(data);
        } catch (error) {
            console.error('Failed to load todos:', error);
            setError('Failed to load todos. Please try again later.');
        } finally {
            setLoading(false);
        }
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!newTodoTitle.trim()) return;

        try {
            const newTodo = await todoApi.create({
                title: newTodoTitle,
                completed: false
            });
            setTodos([...todos, newTodo]);
            setNewTodoTitle('');
        } catch (error) {
            console.error('Failed to create todo:', error);
            setError('Failed to create todo. Please try again.');
        }
    };

    const toggleTodo = async (todo: Todo) => {
        try {
            const updatedTodo = await todoApi.update({
                ...todo,
                completed: !todo.completed
            });
            setTodos(todos.map(t => t.id === todo.id ? updatedTodo : t));
        } catch (error) {
            console.error('Failed to update todo:', error);
            setError('Failed to update todo. Please try again.');
        }
    };

    const deleteTodo = async (id: number) => {
        try {
            await todoApi.delete(id);
            setTodos(todos.filter(todo => todo.id !== id));
        } catch (error) {
            console.error('Failed to delete todo:', error);
            setError('Failed to delete todo. Please try again.');
        }
    };

    return (
        <div className="todo-list">
            <h2>Your Todo List</h2>
            
            <form onSubmit={handleSubmit} className="todo-form">
                <input
                    type="text"
                    value={newTodoTitle}
                    onChange={(e) => setNewTodoTitle(e.target.value)}
                    placeholder="What needs to be done?"
                    disabled={loading}
                />
                <button type="submit" disabled={loading}>Add Task</button>
            </form>

            {loading ? (
                <div className="empty-state">
                    <div className="empty-state-icon">⌛</div>
                    <div className="empty-state-text">Loading your todos...</div>
                </div>
            ) : error ? (
                <div className="empty-state">
                    <div className="empty-state-icon">❌</div>
                    <div className="empty-state-text">{error}</div>
                    <button onClick={loadTodos} className="retry-button">Try Again</button>
                </div>
            ) : todos.length === 0 ? (
                <div className="empty-state">
                    <div className="empty-state-icon">📝</div>
                    <div className="empty-state-text">Your todo list is empty</div>
                    <p className="empty-state-description">Add your first task using the form above!</p>
                </div>
            ) : (
                <ul className="todo-items">
                    {todos.map(todo => (
                        <li key={todo.id} className={`todo-item ${todo.completed ? 'completed' : ''}`}>
                            <input
                                type="checkbox"
                                checked={todo.completed}
                                onChange={() => toggleTodo(todo)}
                            />
                            <span>{todo.title}</span>
                            <button onClick={() => todo.id && deleteTodo(todo.id)}>Delete</button>
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
};