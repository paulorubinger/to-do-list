import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import HomePage from "./Home";
import { addTaskList, editTaskList, listAllTaskLists } from "../services/task-list-service";
import { listAllByTaskList } from "../services/task-service";

vi.mock("../services/task-list-service", () => ({
  addTaskList: vi.fn(),
  editTaskList: vi.fn(),
  listAllTaskLists: vi.fn(),
  searchTaskListsByName: vi.fn(),
}));

vi.mock("../services/task-service", () => ({
  listAllByTaskList: vi.fn(),
}));

afterEach(() => {
  cleanup();
  vi.clearAllMocks();
});

beforeEach(() => {
  Object.defineProperty(window, "matchMedia", {
    writable: true,
    value: vi.fn().mockImplementation((query) => ({
      matches: false,
      media: query,
      onchange: null,
      addListener: vi.fn(),
      removeListener: vi.fn(),
      addEventListener: vi.fn(),
      removeEventListener: vi.fn(),
      dispatchEvent: vi.fn(),
    })),
  });

  const getComputedStyle = window.getComputedStyle.bind(window);
  vi.spyOn(window, "getComputedStyle").mockImplementation((element) =>
    getComputedStyle(element)
  );
});

describe("HomePage", () => {
  it("keeps a newly created list visible after its first rename", async () => {
    const newTaskList = {
      id: 7,
      name: "New list",
      createdAt: "2026-12-12T12:00:00Z",
    };

    listAllTaskLists.mockResolvedValue({ status: 200, data: [] });
    listAllByTaskList.mockResolvedValue({ status: 200, data: [] });
    addTaskList.mockResolvedValue({ status: 201, data: newTaskList });
    editTaskList.mockResolvedValue({
      status: 200,
      data: { ...newTaskList, name: "Renamed list" },
    });

    render(<HomePage />);

    fireEvent.click(await screen.findByRole("button", { name: "Create list" }));
    fireEvent.change(screen.getByLabelText("Task list name"), {
      target: { value: newTaskList.name },
    });
    fireEvent.click(screen.getByRole("button", { name: "Add" }));
    await screen.findByRole("heading", { name: newTaskList.name });

    fireEvent.click(screen.getByAltText("Edit icon"));
    fireEvent.change(screen.getByLabelText("Task list name"), {
      target: { value: "Renamed list" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Save" }));

    await waitFor(() => {
      expect(screen.getByRole("heading", { name: "Renamed list" })).toBeTruthy();
    });
  });
});
