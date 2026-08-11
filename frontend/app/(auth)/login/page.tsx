"use client";

import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Label } from "@/components/ui/Label";
import { FormError } from "@/components/ui/FormError";
import { Card } from "@/components/ui/Card";
import { useLogin } from "@/hooks/useAuth";
import { loginSchema, type LoginInput } from "@/lib/schemas";
import { ApiError } from "@/lib/api-client";
import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import Link from "next/link";
import { Code2 } from "lucide-react";

export default function LoginPage() {
  const login = useLogin();
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginInput>({ resolver: zodResolver(loginSchema) });

  const onSubmit = (data: LoginInput) => login.mutate(data);

  return (
    <div className="flex min-h-screen items-center justify-center bg-canvas bg-grid-fade px-6">
      <Card className="w-full max-w-sm p-8">
        <div className="mb-6 flex items-center gap-2 font-mono text-sm">
          <Code2 className="h-5 w-5 text-accent" />
          interview.ai
        </div>
        <h1 className="text-xl font-semibold text-text-primary">Welcome back</h1>
        <p className="mt-1 text-sm text-text-muted">Log in to continue practicing.</p>

        <form className="mt-6 space-y-4" onSubmit={handleSubmit(onSubmit)}>
          <div>
            <Label htmlFor="email">Email</Label>
            <Input id="email" type="email" autoComplete="email" {...register("email")} />
            <FormError message={errors.email?.message} />
          </div>
          <div>
            <Label htmlFor="password">Password</Label>
            <Input id="password" type="password" autoComplete="current-password" {...register("password")} />
            <FormError message={errors.password?.message} />
          </div>

          {login.isError && (
            <p className="text-sm text-danger">
              {login.error instanceof ApiError ? login.error.message : "Something went wrong. Try again."}
            </p>
          )}

          <Button type="submit" className="w-full" isLoading={login.isPending}>
            Log in
          </Button>
        </form>

        <p className="mt-6 text-center text-sm text-text-muted">
          Don&apos;t have an account?{" "}
          <Link href="/signup" className="text-accent hover:text-accent-hover">
            Sign up
          </Link>
        </p>
      </Card>
    </div>
  );
}
