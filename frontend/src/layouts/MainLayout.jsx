import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { LayoutDashboard, LogOut, CheckSquare, Settings } from "lucide-react";
import { cn } from "../lib/utils";

export default function MainLayout({ children }) {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    return (
        <div className="min-h-screen bg-background text-text flex">
            {/* Sidebar */}
            <aside className="w-64 bg-surface/30 border-r border-white/5 backdrop-blur-md fixed h-full hidden md:flex flex-col">
                <div className="p-6">
                    <h1 className="text-2xl font-bold bg-gradient-to-r from-cyan-400 to-blue-500 bg-clip-text text-transparent">
                        TaskMaster
                    </h1>
                </div>

                <nav className="flex-1 px-4 space-y-2">
                    <NavItem icon={<LayoutDashboard />} label="Projects" onClick={() => navigate('/')} active />
                </nav>

                <div className="p-4 border-t border-white/10">
                    <div className="flex items-center gap-3 mb-4 px-2">
                        <div className="w-8 h-8 rounded-full bg-primary/20 flex items-center justify-center text-primary font-bold">
                            {user?.username.charAt(0).toUpperCase()}
                        </div>
                        <div className="flex-1 overflow-hidden">
                            <p className="text-sm font-medium truncate">{user?.username}</p>
                            <p className="text-xs text-text-muted truncate">{user?.email}</p>
                        </div>
                    </div>
                    <button
                        onClick={logout}
                        className="flex items-center gap-2 text-text-muted hover:text-red-400 w-full px-2 py-2 rounded-md hover:bg-white/5 transition-colors"
                    >
                        <LogOut size={18} />
                        Logout
                    </button>
                </div>
            </aside>

            {/* Main Content */}
            <main className="flex-1 md:ml-64 p-8 overflow-auto">
                {children}
            </main>
        </div>
    );
}

function NavItem({ icon, label, onClick, active }) {
    return (
        <button
            onClick={onClick}
            className={cn(
                "flex items-center gap-3 w-full px-4 py-3 rounded-lg text-sm font-medium transition-all",
                active
                    ? "bg-primary/10 text-primary border border-primary/20 shadow-[0_0_15px_rgba(0,185,226,0.1)]"
                    : "text-text-muted hover:bg-white/5 hover:text-white"
            )}
        >
            {icon}
            {label}
        </button>
    );
}
