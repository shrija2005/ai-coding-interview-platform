import { describe, expect, it } from "vitest";
import { render, screen, fireEvent } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { AiCoachPanel } from "@/components/arena/AiCoachPanel";

function renderWithClient(ui: React.ReactElement) {
  const queryClient = new QueryClient();
  return render(<QueryClientProvider client={queryClient}>{ui}</QueryClientProvider>);
}

describe("AiCoachPanel", () => {
  it("defaults to the Explain tab and switches on click", () => {
    renderWithClient(<AiCoachPanel language="python" sourceCode="print(1)" />);

    expect(screen.getByText(/explain/i)).toBeInTheDocument();

    fireEvent.click(screen.getByRole("button", { name: "Review" }));
    expect(screen.getByText(/click "ask ai" for review/i)).toBeInTheDocument();
  });
});
