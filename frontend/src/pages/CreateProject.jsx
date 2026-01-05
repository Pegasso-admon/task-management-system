import { useForm } from "react-hook-form";
import { useNavigate } from "react-router-dom";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import MainLayout from "../layouts/MainLayout";
import { useAuth } from "../context/AuthContext";
import { Button } from "../components/ui/button";
import { Input } from "../components/ui/input";
import { Card, CardContent, CardHeader, CardTitle, CardFooter } from "../components/ui/card";
import { ArrowLeft, Loader2, Calendar as CalendarIcon } from "lucide-react";
import api from "../api/axios";

export default function CreateProject() {
    const navigate = useNavigate();
    const { register, handleSubmit, formState: { errors } } = useForm();
    const queryClient = useQueryClient();
    const { user } = useAuth(); // Import user

    const createProjectMutation = useMutation({
        mutationFn: async (data) => {
            // Format dates to YYYY-MM-DDTHH:mm:ss (no Z)
            const startDate = data.startDate ? new Date(data.startDate).toISOString().slice(0, 19) : null;
            const endDate = data.endDate ? new Date(data.endDate).toISOString().slice(0, 19) : null;

            const payload = {
                name: data.name,
                description: data.description,
                ownerId: user?.userId,
                startDate: startDate,
                endDate: endDate
            };
            return api.post('/projects', payload);
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['projects'] });
            navigate('/');
        },
        onError: (error) => {
            console.error("Failed to create project", error);
        }
    });

    const onSubmit = (data) => {
        createProjectMutation.mutate(data);
    };

    return (
        <MainLayout>
            <div className="max-w-2xl mx-auto space-y-6">
                <div className="flex items-center gap-4">
                    <Button variant="ghost" size="sm" onClick={() => navigate('/')}>
                        <ArrowLeft className="h-4 w-4 mr-1" /> Back
                    </Button>
                    <h1 className="text-2xl font-bold text-white">New Project</h1>
                </div>

                <Card className="bg-surface/30 border-white/10">
                    <CardHeader>
                        <CardTitle>Project Details</CardTitle>
                        <p className="text-sm text-text-muted">Create a new workspace for your tasks</p>
                    </CardHeader>
                    <CardContent>
                        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
                            {createProjectMutation.isError && (
                                <div className="p-3 bg-red-500/10 border border-red-500/20 text-red-500 rounded text-sm">
                                    {createProjectMutation.error?.response?.data?.detail || createProjectMutation.error?.response?.data?.title || createProjectMutation.error?.message || "Failed to create project. Please try again."}
                                </div>
                            )}

                            <div className="space-y-2">
                                <label className="text-sm font-medium text-text-muted">Project Name</label>
                                <Input
                                    {...register("name", { required: "Name is required" })}
                                    placeholder="e.g. Website Redesign"
                                    className="bg-background/50 border-white/10"
                                />
                                {errors.name && <span className="text-xs text-red-400">{errors.name.message}</span>}
                            </div>

                            <div className="space-y-2">
                                <label className="text-sm font-medium text-text-muted">Description</label>
                                <textarea
                                    {...register("description")}
                                    placeholder="Brief description of the project..."
                                    rows={4}
                                    className="flex w-full rounded-md border border-white/10 bg-background/50 bg-surface/50 px-3 py-2 text-sm text-white ring-offset-background placeholder:text-text-muted focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
                                />
                            </div>

                            <div className="grid grid-cols-2 gap-4">
                                <div className="space-y-2">
                                    <label className="text-sm font-medium text-text-muted">Start Date</label>
                                    <div className="relative">
                                        <Input
                                            type="date"
                                            {...register("startDate")}
                                            className="bg-background/50 border-white/10 pl-10"
                                        />
                                        <CalendarIcon className="absolute left-3 top-2.5 h-4 w-4 text-text-muted" />
                                    </div>
                                </div>
                                <div className="space-y-2">
                                    <label className="text-sm font-medium text-text-muted">End Date</label>
                                    <div className="relative">
                                        <Input
                                            type="date"
                                            {...register("endDate")}
                                            className="bg-background/50 border-white/10 pl-10"
                                        />
                                        <CalendarIcon className="absolute left-3 top-2.5 h-4 w-4 text-text-muted" />
                                    </div>
                                </div>
                            </div>

                            <div className="flex justify-end pt-4">
                                <Button type="submit" disabled={createProjectMutation.isPending}>
                                    {createProjectMutation.isPending && <Loader2 className="animate-spin mr-2 h-4 w-4" />}
                                    Create Project
                                </Button>
                            </div>
                        </form>
                    </CardContent>
                </Card>
            </div>
        </MainLayout>
    );
}
