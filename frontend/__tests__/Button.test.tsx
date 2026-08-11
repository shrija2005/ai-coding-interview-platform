import { describe, expect, it, vi } from "vitest";
import { render, screen, fireEvent } from "@testing-library/react";
import { Button } from "@/components/ui/Button";

describe("Button", () => {
  it("renders its children and responds to clicks", () => {
    const onClick = vi.fn();
    render(<Button onClick={onClick}>Run code</Button>);

    const button = screen.getByRole("button", { name: "Run code" });
    fireEvent.click(button);

    expect(onClick).toHaveBeenCalledOnce();
  });

  it("disables interaction while isLoading", () => {
    render(<Button isLoading>Submit</Button>);
    expect(screen.getByRole("button")).toBeDisabled();
  });
});
