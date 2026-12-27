
import Login from "./Login";
import api from "./api/axiosConfig";
import { useState, useEffect, useRef } from "react";
import {
  LayoutDashboard, Package, Truck, Warehouse, ArrowLeftRight,
  ShoppingCart, Boxes, RefreshCw, Users, Search, Bell,
  Menu, TrendingUp, TrendingDown, AlertTriangle, LogOut,
  UserCircle, Settings, ChevronDown, User
} from "lucide-react";
import "./App.css";

const menuItems = [
  { name: "Dashboard", icon: LayoutDashboard },
  { name: "Products", icon: Package },
  { name: "Suppliers", icon: Truck },
  { name: "Warehouses", icon: Warehouse },
  { name: "Inventory", icon: ArrowLeftRight },
  { name: "Purchase Orders", icon: ShoppingCart },
  { name: "Warehouse Stock", icon: Boxes },
  { name: "Smart Reorder", icon: RefreshCw },
  { name: "Users", icon: Users }
];

const transactions = [
  { id: "TRX001", product: "Dell Laptop", type: "Stock In", quantity: "+25", date: "27 Dec 2026", status: "Completed" },
  { id: "TRX002", product: "HP Monitor", type: "Stock Out", quantity: "-10", date: "27 Dec 2026", status: "Completed" },
  { id: "TRX003", product: "Wireless Mouse", type: "Stock In", quantity: "+50", date: "26 Dec 2026", status: "Completed" },
  { id: "TRX004", product: "Keyboard", type: "Stock Out", quantity: "-8", date: "26 Dec 2026", status: "Completed" }
];

function App() {
  const [activePage, setActivePage] = useState("Dashboard");
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [profileOpen, setProfileOpen] = useState(false);
  const [accountPage, setAccountPage] = useState("");

  const profileRef = useRef(null);

  // Restore authentication from saved JWT token
  const [isAuthenticated, setIsAuthenticated] = useState(
    Boolean(localStorage.getItem("token"))
  );

  // Dashboard statistics
  const [stats, setStats] = useState({
    totalProducts: 0,
    totalSuppliers: 0,
    totalWarehouses: 0,
    lowStockItems: 0
  });

  const [statsLoading, setStatsLoading] = useState(true);
  const [statsError, setStatsError] = useState("");

  // Fetch dashboard statistics
  useEffect(() => {
    if (!isAuthenticated) return;

    const fetchDashboardStats = async () => {
      try {
        setStatsLoading(true);
        setStatsError("");

        const response = await api.get("/dashboard/stats");

        setStats({
          totalProducts: response.data.totalProducts ?? 0,
          totalSuppliers: response.data.totalSuppliers ?? 0,
          totalWarehouses: response.data.totalWarehouses ?? 0,
          lowStockItems: response.data.lowStockItems ?? 0
        });
      } catch (error) {
        console.error("Dashboard API error:", error);
        setStatsError("Unable to load dashboard statistics.");
      } finally {
        setStatsLoading(false);
      }
    };

    fetchDashboardStats();
  }, [isAuthenticated]);

  // Close profile dropdown when clicking outside
  useEffect(() => {
    function handleClickOutside(event) {
      if (profileRef.current && !profileRef.current.contains(event.target)) {
        setProfileOpen(false);
      }
    }

    document.addEventListener("mousedown", handleClickOutside);

    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, []);

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("username");
    window.location.href = "/";
  };

  const username = localStorage.getItem("username") || "Admin";
  const role = localStorage.getItem("role") || "Administrator";

  if (!isAuthenticated) {
    return (
      <Login onLogin={() => setIsAuthenticated(true)} />
    );
  }

  return (
    <div className="app-layout">

      <aside className={`sidebar ${sidebarOpen ? "" : "collapsed"}`}>
        <div className="brand">
          <div className="brand-icon">
            <Package size={25} />
          </div>

          {sidebarOpen && (
            <div>
              <h2>SmartStock</h2>
              <span>Inventory System</span>
            </div>
          )}
        </div>

        <p className="menu-heading">
          {sidebarOpen ? "MAIN MENU" : "MENU"}
        </p>

        <nav>
          {menuItems.map((item) => {
            const Icon = item.icon;

            return (
              <button
                key={item.name}
                className={`nav-item ${activePage === item.name ? "active" : ""}`}
                onClick={() => {
                  setActivePage(item.name);
                  setAccountPage("");
                }}
                title={item.name}
              >
                <Icon size={20} />
                {sidebarOpen && <span>{item.name}</span>}
              </button>
            );
          })}
        </nav>

        <button className="logout-button" onClick={handleLogout}>
          <LogOut size={20} />
          {sidebarOpen && <span>Logout</span>}
        </button>
      </aside>

      <main className="main-content">

        <header className="topbar">
          <div className="topbar-left">
            <button
              className="menu-toggle"
              onClick={() => setSidebarOpen(!sidebarOpen)}
            >
              <Menu size={23} />
            </button>

            <div>
              <h2>{accountPage || activePage}</h2>
              <p>Smart Inventory Management System</p>
            </div>
          </div>

          <div className="topbar-right">
            <div className="search-box">
              <Search size={18} />
              <input placeholder="Search anything..." />
            </div>

            <button className="notification-button" aria-label="Notifications">
              <Bell size={21} />
              <span></span>
            </button>

            <div className="profile-wrapper" ref={profileRef}>
              <button
                className="profile"
                onClick={() => setProfileOpen(!profileOpen)}
                aria-expanded={profileOpen}
              >
                <div className="avatar">
                  {username.charAt(0).toUpperCase()}
                </div>

                <div className="profile-info">
                  <strong>{username}</strong>
                  <small>{role}</small>
                </div>

                <ChevronDown
                  size={17}
                  className={profileOpen ? "chevron-rotate" : ""}
                />
              </button>

              {profileOpen && (
                <div className="profile-dropdown">
                  <div className="dropdown-user">
                    <div className="dropdown-avatar">
                      {username.charAt(0).toUpperCase()}
                    </div>

                    <div>
                      <strong>{username}</strong>
                      <p>Logged-in user</p>
                    </div>
                  </div>

                  <div className="dropdown-divider"></div>

                  <button
                    onClick={() => {
                      setAccountPage("My Profile");
                      setProfileOpen(false);
                    }}
                  >
                    <UserCircle size={18} />
                    My Profile
                  </button>

                  <button
                    onClick={() => {
                      setAccountPage("Account Settings");
                      setProfileOpen(false);
                    }}
                  >
                    <Settings size={18} />
                    Account Settings
                  </button>

                  <div className="dropdown-divider"></div>

                  <button className="dropdown-logout" onClick={handleLogout}>
                    <LogOut size={18} />
                    Logout
                  </button>
                </div>
              )}
            </div>
          </div>
        </header>

        {accountPage === "My Profile" ? (

          <section className="placeholder-page">
            <div className="placeholder-icon">
              <User size={38} />
            </div>

            <h1>My Profile</h1>

            <div className="account-details">
              <p><strong>Name:</strong> {username}</p>
              <p><strong>Role:</strong> {role}</p>
            </div>

            <button onClick={() => setAccountPage("")}>
              Back to Dashboard
            </button>
          </section>

        ) : accountPage === "Account Settings" ? (

          <section className="placeholder-page">
            <div className="placeholder-icon">
              <Settings size={38} />
            </div>

            <h1>Account Settings</h1>
            <p>Account management settings will be connected next.</p>

            <button onClick={() => setAccountPage("")}>
              Back to Dashboard
            </button>
          </section>

        ) : activePage === "Dashboard" ? (

          <section className="dashboard">

            <div className="welcome-section">
              <div>
                <h1>Welcome back, {username} 👋</h1>
                <p>Here's what's happening with your inventory today.</p>
              </div>

              <span className="date-label">27 December 2026</span>
            </div>

            {statsError && (
              <p className="warning-text">{statsError}</p>
            )}

            <div className="stats-grid">

              <div className="stat-card">
                <div className="stat-top">
                  <span>Total Products</span>
                  <div className="stat-icon blue">
                    <Package />
                  </div>
                </div>

                <h2>
                  {statsLoading ? "..." : stats.totalProducts.toLocaleString()}
                </h2>

                <p>
                  <TrendingUp size={15} />
                  Inventory overview
                </p>
              </div>

              <div className="stat-card">
                <div className="stat-top">
                  <span>Total Suppliers</span>
                  <div className="stat-icon purple">
                    <Truck />
                  </div>
                </div>

                <h2>
                  {statsLoading ? "..." : stats.totalSuppliers.toLocaleString()}
                </h2>

                <p>
                  <TrendingUp size={15} />
                  Supplier network
                </p>
              </div>

              <div className="stat-card">
                <div className="stat-top">
                  <span>Total Warehouses</span>
                  <div className="stat-icon orange">
                    <Warehouse />
                  </div>
                </div>

                <h2>
                  {statsLoading ? "..." : stats.totalWarehouses.toLocaleString()}
                </h2>

                <p>
                  <TrendingUp size={15} />
                  Storage locations
                </p>
              </div>

              <div className="stat-card">
                <div className="stat-top">
                  <span>Low Stock Items</span>
                  <div className="stat-icon red">
                    <AlertTriangle />
                  </div>
                </div>

                <h2>
                  {statsLoading ? "..." : stats.lowStockItems.toLocaleString()}
                </h2>

                <p className="warning-text">
                  <TrendingDown size={15} />
                  Needs attention
                </p>
              </div>

            </div>

            <div className="dashboard-grid">

              <div className="panel transactions-panel">
                <div className="panel-header">
                  <div>
                    <h3>Recent Transactions</h3>
                    <p>Latest inventory movements</p>
                  </div>

                  <button
                    className="view-button"
                    onClick={() => setActivePage("Inventory")}
                  >
                    View All
                  </button>
                </div>

                <div className="table-wrapper">
                  <table>
                    <thead>
                      <tr>
                        <th>Transaction ID</th>
                        <th>Product</th>
                        <th>Type</th>
                        <th>Quantity</th>
                        <th>Date</th>
                        <th>Status</th>
                      </tr>
                    </thead>

                    <tbody>
                      {transactions.map((item) => (
                        <tr key={item.id}>
                          <td>{item.id}</td>

                          <td>
                            <strong>{item.product}</strong>
                          </td>

                          <td>{item.type}</td>

                          <td className={
                            item.quantity.startsWith("+")
                              ? "positive"
                              : "negative"
                          }>
                            {item.quantity}
                          </td>

                          <td>{item.date}</td>

                          <td>
                            <span className="status">{item.status}</span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              <div className="panel stock-panel">
                <div className="panel-header">
                  <div>
                    <h3>Stock Overview</h3>
                    <p>Inventory health summary</p>
                  </div>
                </div>

                <div className="stock-item">
                  <div className="stock-label">
                    <span>In Stock</span>
                    <strong>78%</strong>
                  </div>

                  <div className="progress">
                    <div
                      className="progress-fill green-fill"
                      style={{ width: "78%" }}
                    />
                  </div>
                </div>

                <div className="stock-item">
                  <div className="stock-label">
                    <span>Low Stock</span>
                    <strong>15%</strong>
                  </div>

                  <div className="progress">
                    <div
                      className="progress-fill orange-fill"
                      style={{ width: "15%" }}
                    />
                  </div>
                </div>

                <div className="stock-item">
                  <div className="stock-label">
                    <span>Out of Stock</span>
                    <strong>7%</strong>
                  </div>

                  <div className="progress">
                    <div
                      className="progress-fill red-fill"
                      style={{ width: "7%" }}
                    />
                  </div>
                </div>

                <div className="stock-alert">
                  <AlertTriangle size={20} />

                  <div>
                    <strong>
                      {statsLoading ? "Loading..." : `${stats.lowStockItems} products need attention`}
                    </strong>

                    <p>Review low-stock products and reorder.</p>
                  </div>
                </div>
              </div>

            </div>
          </section>

        ) : (

          <section className="placeholder-page">
            <div className="placeholder-icon">
              {(() => {
                const selected = menuItems.find(
                  (item) => item.name === activePage
                );

                const Icon = selected?.icon || Package;

                return <Icon size={38} />;
              })()}
            </div>

            <h1>{activePage}</h1>

            <p>
              This module will be implemented and connected to the backend next.
            </p>

            <button onClick={() => setActivePage("Dashboard")}>
              Back to Dashboard
            </button>
          </section>

        )}

      </main>
    </div>
  );
}

export default App;
