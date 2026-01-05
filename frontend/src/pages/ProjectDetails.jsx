import { useNavigate, useParams } from "react-router-dom";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import MainLayout from "../layouts/MainLayout";
import api from "../api/axios";
import { Button } from "../components/ui/button";
import { Card, CardContent } from "../components/ui/card";
import { ArrowLeft, Plus, CheckCircle2, Clock, CheckCircle, ArrowRight, ArrowLeft as ArrowLeftIcon, AlertCircle } from "lucide-react";
import { Loader2 } from "lucide-react";
import { useState } from "react";
import { Input } from "../components/ui/input";
import { useAuth } from "../context/AuthContext";

export default function ProjectDetails() {
    const { id } = useParams();
    const navigate = useNavigate();
    const queryClient = useQueryClient();
    const [isCreatingTask, setIsCreatingTask] = useState(false);
    const [newTaskTitle, setNewTaskTitle] = useState("");
    const [newTaskDesc, setNewTaskDesc] = useState("");
    const { user } = useAuth();

    const { data: project, isLoading: projectLoading } = useQuery({
        queryKey: ['project', id],
        queryFn: async () => {
            const res = await api.get(`/projects/${id}`);
            return res.data;
        }
    });

    const { data: tasks, isLoading: tasksLoading } = useQuery({
        queryKey: ['tasks', id],
        queryFn: async () => {
            const res = await api.get(`/tasks?projectId=${id}&size=100`);
            const allTasks = res.data.content;
            return allTasks.filter(t => t.projectId === id);
        }
    });

    const createTaskMutation = useMutation({
        mutationFn: async (data) => {
            return api.post('/tasks', data);
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['tasks', id] });
            setIsCreatingTask(false);
            setNewTaskTitle("");
            setNewTaskDesc("");
        },
        onError: (error) => {
            alert(error?.response?.data?.detail || "Error creating task");
        }
    });

    const updateTaskStatusMutation = useMutation({
        mutationFn: async ({ task, status }) => {
            return api.put(`/tasks/${task.id}`, {
                title: task.title,
                description: task.description,
                status: status,
                priority: task.priority,
                dueDate: task.dueDate
            });
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['tasks', id] });
        },
        onError: (error) => {
            alert(error?.response?.data?.detail || "Error updating task");
        }
    });

    const activateProjectMutation = useMutation({
        mutationFn: async () => {
            return api.post(`/projects/${id}/activate`);
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['project', id] });
        },
        onError: (error) => {
            alert(error?.response?.data?.detail || "Error activating project");
        }
    });

    const revertToDraftMutation = useMutation({
        mutationFn: async () => {
            return api.post(`/projects/${id}/draft`);
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['project', id] });
        },
        onError: (error) => {
            alert(error?.response?.data?.detail || "Error reverting project to draft");
        }
    });

    const completeTaskMutation = useMutation({
        mutationFn: async (taskId) => {
            return api.post(`/tasks/${taskId}/complete`);
        },
        onSuccess: () => {
            queryClient.invalidateQueries({ queryKey: ['tasks', id] });
        },
        onError: (error) => {
            alert(error?.response?.data?.detail || "Error completing task");
        }
    });

    const handleCreateTask = () => {
        if (!project) return;
        createTaskMutation.mutate({
            title: newTaskTitle,
            description: newTaskDesc,
            projectId: id,
            assignedTo: user.userId || project.ownerId,
            dueDate: new Date(Date.now() + 86400000 * 7).toISOString().slice(0, 19)
        });
    };

    if (projectLoading || tasksLoading) {
        return (
            <MainLayout>
                <div className="flex items-center justify-center h-full">
                    <Loader2 className="animate-spin h-8 w-8 text-primary" />
                </div>
            </MainLayout>
        )
    }

    if (!project) return <MainLayout>Project not found</MainLayout>;

    const isOwner = user?.userId === project.ownerId;

    return (
        <MainLayout>
            <div className="space-y-6">
                <div className="flex items-center justify-between">
                    <div className="flex items-center gap-4">
                        <Button variant="ghost" size="sm" onClick={() => navigate('/')}>
                            <ArrowLeft className="h-4 w-4 mr-1" /> Back
                        </Button>
                        <h1 className="text-2xl font-bold text-white">{project.name}</h1>
                        <span className={`px-2 py-1 rounded text-xs ${project.status === 'ACTIVE' ? 'bg-green-500/20 text-green-400' :
                            project.status === 'COMPLETED' ? 'bg-blue-500/20 text-blue-400' :
                                'bg-white/5 text-text-muted'}`}>
                            {project.status}
                        </span>

                        {/* Activation Button */}
                        {isOwner && project.status === 'DRAFT' && (
                            <Button
                                size="sm"
                                className="bg-green-600 hover:bg-green-700 text-white border-none ml-2"
                                onClick={() => activateProjectMutation.mutate()}
                                disabled={activateProjectMutation.isPending}
                            >
                                {activateProjectMutation.isPending ? <Loader2 className="animate-spin h-3 w-3 mr-1" /> : <CheckCircle className="h-4 w-4 mr-1" />}
                                Activate Project
                            </Button>
                        )}

                        {/* Revert to Draft Button */}
                        {isOwner && project.status === 'ACTIVE' && (
                            <Button
                                size="sm"
                                className="bg-yellow-600 hover:bg-yellow-700 text-white border-none ml-2"
                                onClick={() => revertToDraftMutation.mutate()}
                                disabled={revertToDraftMutation.isPending}
                            >
                                {revertToDraftMutation.isPending ? <Loader2 className="animate-spin h-3 w-3 mr-1" /> : <AlertCircle className="h-4 w-4 mr-1" />}
                                Return to Draft
                            </Button>
                        )}
                    </div>
                    {!isOwner && (
                        <div className="flex items-center gap-2 text-amber-500 bg-amber-500/10 px-3 py-1.5 rounded-lg border border-amber-500/20">
                            <AlertCircle className="h-4 w-4" />
                            <span className="text-sm font-medium">View Only (Not Owner)</span>
                        </div>
                    )}
                </div>

                <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                    <TaskColumn
                        title="To Do"
                        tasks={tasks?.filter(t => t.status === 'TODO') || []}
                        onComplete={(id) => completeTaskMutation.mutate(id)}
                        onStatusChange={(task, status) => updateTaskStatusMutation.mutate({ task, status })}
                        isCreating={isCreatingTask}
                        onCreateOpen={() => setIsCreatingTask(true)}
                        onCreateCancel={() => setIsCreatingTask(false)}
                        onCreateSubmit={handleCreateTask}
                        newTitle={newTaskTitle}
                        setNewTitle={setNewTaskTitle}
                        newDesc={newTaskDesc}
                        setNewDesc={setNewTaskDesc}
                        creating={createTaskMutation.isPending}
                        isOwner={isOwner}
                    />
                    <TaskColumn
                        title="In Progress"
                        tasks={tasks?.filter(t => t.status === 'IN_PROGRESS') || []}
                        onComplete={(id) => completeTaskMutation.mutate(id)}
                        onStatusChange={(task, status) => updateTaskStatusMutation.mutate({ task, status })}
                        isOwner={isOwner}
                    />
                    <TaskColumn
                        title="Completed"
                        tasks={tasks?.filter(t => t.status === 'COMPLETED') || []}
                        onComplete={(id) => completeTaskMutation.mutate(id)}
                        isOwner={isOwner}
                    />
                </div>
            </div>
        </MainLayout>
    );
}

function TaskColumn({ title, tasks, onComplete, onStatusChange, isCreating, onCreateOpen, onCreateCancel, onCreateSubmit, newTitle, setNewTitle, newDesc, setNewDesc, creating, isOwner }) {
    return (
        <div className="bg-surface/20 rounded-xl p-4 min-h-[500px]">
            <div className="flex justify-between items-center mb-4">
                <h3 className="font-semibold text-white">{title}</h3>
                <span className="text-xs bg-white/10 px-2 py-0.5 rounded text-text-muted">{tasks.length}</span>
            </div>

            <div className="space-y-3">
                {isCreating && title === 'To Do' && (
                    <Card className="border-primary/50 bg-surface/50">
                        <CardContent className="p-3 space-y-2">
                            <Input placeholder="Task Title" value={newTitle} onChange={e => setNewTitle(e.target.value)} autoFocus />
                            <Input placeholder="Description" value={newDesc} onChange={e => setNewDesc(e.target.value)} />
                            <div className="flex gap-2 justify-end mt-2">
                                <Button size="sm" variant="ghost" onClick={onCreateCancel}>Cancel</Button>
                                <Button size="sm" onClick={onCreateSubmit} disabled={creating || !newTitle}>
                                    {creating ? <Loader2 className="animate-spin h-3 w-3" /> : 'Add'}
                                </Button>
                            </div>
                        </CardContent>
                    </Card>
                )}

                {tasks.map((task) => (
                    <Card key={task.id} className="bg-surface/40 hover:bg-surface/60 transition-colors border-white/5">
                        <CardContent className="p-3">
                            <h4 className="font-medium text-white mb-1">{task.title}</h4>
                            <p className="text-xs text-text-muted line-clamp-2 mb-3">{task.description}</p>
                            <div className="flex justify-between items-center">
                                <div className="flex items-center gap-1 text-xs text-text-muted">
                                    <Clock className="h-3 w-3" />
                                    <span>{new Date(task.dueDate).toLocaleDateString()}</span>
                                </div>

                                {isOwner && task.status !== 'COMPLETED' && (
                                    <div className="flex gap-1">
                                        {task.status === 'IN_PROGRESS' && (
                                            <button
                                                onClick={() => onStatusChange(task, 'TODO')}
                                                className="text-gray-400 hover:text-white transition-colors p-1"
                                                title="Move back to To Do"
                                            >
                                                <ArrowLeftIcon className="h-4 w-4" />
                                            </button>
                                        )}

                                        {task.status === 'TODO' && (
                                            <button
                                                onClick={() => onStatusChange(task, 'IN_PROGRESS')}
                                                className="text-gray-400 hover:text-blue-400 transition-colors p-1"
                                                title="Move to In Progress"
                                            >
                                                <ArrowRight className="h-4 w-4" />
                                            </button>
                                        )}

                                        <button
                                            onClick={() => onComplete(task.id)}
                                            className="text-gray-400 hover:text-green-400 transition-colors p-1 ml-1"
                                            title="Complete Task"
                                        >
                                            <CheckCircle2 className="h-4 w-4" />
                                        </button>
                                    </div>
                                )}

                                {task.status === 'COMPLETED' && (
                                    <CheckCircle className="h-4 w-4 text-green-500" />
                                )}
                            </div>
                        </CardContent>
                    </Card>
                ))}

                {!isCreating && title === 'To Do' && isOwner && (
                    <button onClick={onCreateOpen} className="w-full py-2 text-sm text-text-muted hover:text-white hover:bg-white/5 rounded-lg border border-dashed border-white/10 transition-colors flex items-center justify-center gap-2">
                        <Plus className="h-4 w-4" /> Add Task
                    </button>
                )}
            </div>
        </div>
    );
}
