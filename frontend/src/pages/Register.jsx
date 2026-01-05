import { useForm } from "react-hook-form";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Card, CardContent, CardHeader, CardTitle, CardFooter } from "../components/ui/card";
import api from "../api/axios";
import { useState } from "react";
import { Loader2 } from "lucide-react";

export default function Register() {
    const { register, handleSubmit, formState: { errors }, watch } = useForm();
    const { login } = useAuth();
    const navigate = useNavigate();
    const [error, setError] = useState(null);
    const [isLoading, setIsLoading] = useState(false);

    const onSubmit = async (data) => {
        setIsLoading(true);
        setError(null);
        try {
            const response = await api.post('/auth/register', data);
            login(response.data);
            navigate('/');
        } catch (err) {
            setError(err.response?.data?.detail || 'Registration failed');
        } finally {
            setIsLoading(false);
        }
    };

    const password = watch("password");

    return (
        <div className="min-h-screen bg-background flex flex-col items-center justify-center p-4 relative overflow-hidden">
            <div className="absolute top-0 right-0 w-96 h-96 bg-primary/20 rounded-full blur-[120px] translate-x-1/2 -translate-y-1/2" />
            <div className="absolute bottom-0 left-0 w-96 h-96 bg-surface-light/20 rounded-full blur-[120px] -translate-x-1/2 translate-y-1/2" />

            <Card className="w-full max-w-md border-white/10 shadow-2xl bg-surface/30 backdrop-blur-xl relative z-10">
                <CardHeader className="space-y-1 text-center pb-8">
                    <CardTitle className="text-3xl font-bold bg-gradient-to-r from-cyan-400 to-blue-500 bg-clip-text text-transparent">
                        Create Account
                    </CardTitle>
                    <p className="text-sm text-text-muted">Join TaskMaster today</p>
                </CardHeader>
                <CardContent>
                    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
                        {error && (
                            <div className="p-3 rounded-md bg-red-500/10 border border-red-500/20 text-red-500 text-sm">
                                {error}
                            </div>
                        )}
                        <div className="space-y-2">
                            <label className="text-sm font-medium text-text-muted">Username</label>
                            <Input
                                {...register("username", { required: "Username is required", minLength: { value: 3, message: "Min 3 chars" } })}
                                placeholder="johndoe"
                                className="bg-background/50 border-white/10"
                            />
                            {errors.username && <span className="text-xs text-red-400">{errors.username.message}</span>}
                        </div>
                        <div className="space-y-2">
                            <label className="text-sm font-medium text-text-muted">Email</label>
                            <Input
                                type="email"
                                {...register("email", { required: "Email is required" })}
                                placeholder="john@example.com"
                                className="bg-background/50 border-white/10"
                            />
                            {errors.email && <span className="text-xs text-red-400">{errors.email.message}</span>}
                        </div>
                        <div className="space-y-2">
                            <label className="text-sm font-medium text-text-muted">Password</label>
                            <Input
                                type="password"
                                {...register("password", { required: "Password is required", minLength: { value: 6, message: "Min 6 chars" } })}
                                placeholder="••••••••"
                                className="bg-background/50 border-white/10"
                            />
                            {errors.password && <span className="text-xs text-red-400">{errors.password.message}</span>}
                        </div>
                        <div className="space-y-2">
                            <label className="text-sm font-medium text-text-muted">Confirm Password</label>
                            <Input
                                type="password"
                                {...register("confirmPassword", {
                                    required: "Please confirm password",
                                    validate: (val) => val === password || "Passwords do not match"
                                })}
                                placeholder="••••••••"
                                className="bg-background/50 border-white/10"
                            />
                            {errors.confirmPassword && <span className="text-xs text-red-400">{errors.confirmPassword.message}</span>}
                        </div>
                        <Button className="w-full mt-4" disabled={isLoading}>
                            {isLoading ? <Loader2 className="animate-spin mr-2 h-4 w-4" /> : null}
                            Sign Up
                        </Button>
                    </form>
                </CardContent>
                <CardFooter className="justify-center border-t border-white/5 pt-6">
                    <p className="text-sm text-text-muted">
                        Already have an account?{" "}
                        <Link to="/login" className="text-primary hover:text-primary-hover font-medium hover:underline">
                            Sign In
                        </Link>
                    </p>
                </CardFooter>
            </Card>
        </div>
    );
}
