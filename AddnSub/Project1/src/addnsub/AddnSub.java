package addnsub;

import java.util.Scanner;

public class AddnSub {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);

		System.out.println("Enter the first number: ");
		int num1 = scanner.nextInt();

		System.out.println("Enter the second number: ");
		int num2 = scanner.nextInt();

		System.out.println("Enter the operator (+ or -): ");
		String operator = scanner.next();

		if (operator.equals("+")) {
			int sum = num1 + num2;
			System.out.println("The sum of " + num1 + " and " + num2 + " is: " + sum);
		} else if (operator.equals("-")) {
			int difference = num1 - num2;
			System.out.println("The difference of " + num1 + " and " + num2 + " is: " + difference);
		} else {
			System.out.println("Invalid operator selected! Please use '+' or '-'.");
		}

		scanner.close();
	}
}