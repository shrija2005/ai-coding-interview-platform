import { describe, expect, it } from "vitest";
import { loginSchema, signupSchema } from "@/lib/schemas";

describe("loginSchema", () => {
  it("accepts a valid email/password pair", () => {
    const result = loginSchema.safeParse({ email: "user@example.com", password: "secret" });
    expect(result.success).toBe(true);
  });

  it("rejects an invalid email", () => {
    const result = loginSchema.safeParse({ email: "not-an-email", password: "secret" });
    expect(result.success).toBe(false);
  });
});

describe("signupSchema", () => {
  it("rejects a password shorter than 8 characters", () => {
    const result = signupSchema.safeParse({
      email: "user@example.com",
      password: "short",
      displayName: "Jane",
    });
    expect(result.success).toBe(false);
  });

  it("accepts a valid signup payload", () => {
    const result = signupSchema.safeParse({
      email: "user@example.com",
      password: "longenough123",
      displayName: "Jane",
    });
    expect(result.success).toBe(true);
  });
});
