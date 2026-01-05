import { useQuery } from "@tanstack/react-query";
import MainLayout from "../layouts/MainLayout";
import api from "../api/axios";
import { Card, CardContent, CardHeader, CardTitle, CardFooter } from "../components/ui/card";
import { Button } from "../components/ui/button";
import { Plus, Calendar, ArrowRight, FolderOpen } from "lucide-react";
import { format } from "date-fns";
import { useNavigate } from "react-router-dom";

export default function Dashboard() {
    const navigate = useNavigate();
    const { data: projects, isLoading, isError } = useQuery({
        queryKey: ['projects'],
        queryFn: async () => {
            const res = await api.get('/projects');
            return res.data;
        }
    });

    return (
        <MainLayout>
            <div className="space-y-8">
                <div className="flex items-center justify-between">
                    <div>
                        <h2 className="text-3xl font-bold text-white tracking-tight">Dashboard</h2>
                        <p className="text-text-muted mt-1">Manage your projects and track progress</p>
                    </div>
                    <Button onClick={() => navigate('/projects/new')}>
                        <Plus className="mr-2 h-4 w-4" />
                        New Project
                    </Button>
                </div>

                {isLoading ? (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {[1, 2, 3].map((i) => (
                            <div key={i} className="h-48 rounded-xl bg-surface/30 animate-pulse" />
                        ))}
                    </div>
                ) : isError ? (
                    <div className="text-red-400 p-4 border border-red-500/20 rounded-lg bg-red-500/5">
                        Failed to load projects. Please try again later.
                    </div>
                ) : projects?.length === 0 ? (
                    <div className="flex flex-col items-center justify-center p-12 border border-dashed border-white/10 rounded-xl bg-surface/20">
                        <FolderOpen className="h-12 w-12 text-text-muted mb-4" />
                        <h3 className="text-lg font-medium text-white">No projects found</h3>
                        <p className="text-text-muted mb-6">Get started by creating your first project.</p>
                        <Button variant="outline" onClick={() => navigate('/projects/new')}>Create Project</Button>
                    </div>
                ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {projects?.map((project) => (
                            <Card key={project.id} className="group hover:border-primary/50 transition-colors cursor-pointer" onClick={() => navigate(`/projects/${project.id}`)}>
                                <CardHeader>
                                    <div className="flex justify-between items-start">
                                        <CardTitle className="text-xl group-hover:text-primary transition-colors">{project.name}</CardTitle>
                                        <span className={`px-2.5 py-0.5 rounded-full text-xs font-medium border ${project.status === 'ACTIVE' ? 'bg-green-500/10 text-green-400 border-green-500/20' :
                                                project.status === 'COMPLETED' ? 'bg-blue-500/10 text-blue-400 border-blue-500/20' :
                                                    'bg-gray-500/10 text-gray-400 border-gray-500/20'
                                            }`}>
                                            {project.status}
                                        </span>
                                    </div>
                                </CardHeader>
                                <CardContent>
                                    <p className="text-text-muted text-sm line-clamp-2">{project.description}</p>
                                </CardContent>
                                <CardFooter className="flex justify-between items-center text-sm text-text-muted border-t border-white/5 pt-4 mt-2">
                                    <div className="flex items-center gap-2">
                                        <Calendar className="h-3.5 w-3.5" />
                                        {project.startDate ? format(new Date(project.startDate), 'MMM d, yyyy') : 'No date'}
                                    </div>
                                    <ArrowRight className="h-4 w-4 opacity-0 group-hover:opacity-100 -translate-x-2 group-hover:translate-x-0 transition-all text-primary" />
                                </CardFooter>
                            </Card>
                        ))}
                    </div>
                )}
            </div>
        </MainLayout>
    );
}
