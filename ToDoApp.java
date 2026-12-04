package miniProjects.todoListApp;

import java.util.ArrayList;
import java.util.Scanner;

public class ToDoApp {
    private static ArrayList<Task> tasks=new ArrayList<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int choice;

        do{
            System.out.println("---To-Do List---");
            System.out.println("1. Add Task");
            System.out.println("2. View Task");
            System.out.println("3. Mark Task as Done");
            System.out.println("4. Delete Task");
            System.out.println("0. Exit Program");
            System.out.println("Enter your choice: ");
            choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1-> addTask(scanner);
                case 2-> viewTasks();
                case 3-> markTaskDone(scanner);
                case 4-> deleteTask(scanner);
                case 0-> System.out.println("Goodbye!");
                default -> System.out.println("Invalid choice");
            }
        }while (choice !=0 );
    }
    private static void addTask(Scanner scanner) {
        System.out.println("Enter task: ");
        String description = scanner.nextLine();
        tasks.add(new Task(description));
        System.out.println("Task added");
    }
