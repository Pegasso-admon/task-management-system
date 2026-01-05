import * as React from "react"
import { cn } from "../../lib/utils"

const Button = React.forwardRef(
    ({ className, variant = 'primary', size = 'md', ...props }, ref) => {

        const variants = {
            primary: "bg-primary text-white hover:bg-primary-hover shadow-lg shadow-primary/20 border-transparent",
            secondary: "bg-surface-light text-white hover:bg-surface border-transparent",
            outline: "border-primary text-primary hover:bg-primary/10 border-2",
            ghost: "text-text-muted hover:text-white hover:bg-white/5",
            danger: "bg-red-600 text-white hover:bg-red-700 shadow-md",
        }

        const sizes = {
            sm: "h-8 px-3 text-sm",
            md: "h-10 px-4 py-2",
            lg: "h-12 px-8 text-lg",
        }

        return (
            <button
                className={cn(
                    "inline-flex items-center justify-center rounded-lg font-medium transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary disabled:pointer-events-none disabled:opacity-50",
                    variants[variant],
                    sizes[size],
                    className
                )}
                ref={ref}
                {...props}
            />
        )
    }
)
Button.displayName = "Button"

export { Button }
