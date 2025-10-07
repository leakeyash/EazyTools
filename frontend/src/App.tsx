import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom'
import './App.css'
import { TodoList } from './components/TodoList'
import { SalaryCalculator } from './components/SalaryCalculator'

function App() {
  return (
    <Router>
      <div className="app">
        <header className="app-header">
          <div className="nav-container">
            <Link to="/" className="nav-logo">
              Tools Platform
            </Link>
            <ul className="nav-menu">
              <li>
                <Link to="/">Todo List</Link>
              </li>
              <li>
                <Link to="/calculator">工资计算器</Link>
              </li>
              <li>
                <Link to="/about">About</Link>
              </li>
            </ul>
          </div>
        </header>

        <main className="main-content">
          <Routes>
            <Route path="/" element={
              <>
                <section className="welcome-section">
                  <h1 className="welcome-title">Welcome to Tools Platform</h1>
                  <p className="welcome-subtitle">Your all-in-one productivity solution</p>
                </section>

                <div className="feature-grid">
                  <div className="feature-card">
                    <div className="feature-icon">📝</div>
                    <h3 className="feature-title">Task Management</h3>
                    <p className="feature-description">
                      Organize your tasks efficiently with our intuitive todo list system.
                    </p>
                  </div>
                  <div className="feature-card">
                    <div className="feature-icon">💰</div>
                    <h3 className="feature-title">Salary Calculator</h3>
                    <p className="feature-description">
                      Calculate your net salary with our comprehensive salary calculator.
                    </p>
                  </div>
                  <div className="feature-card">
                    <div className="feature-icon">📊</div>
                    <h3 className="feature-title">Progress Analytics</h3>
                    <p className="feature-description">
                      Visualize your productivity with detailed analytics.
                    </p>
                  </div>
                </div>

                <TodoList />
              </>
            } />
            <Route path="/calculator" element={<SalaryCalculator />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
