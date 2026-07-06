package addnsub;

import java.util.Scanner;

public class AddnSub {

	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);

		System.out.println("Enter the first number: ");
		double num1 = scanner.nextInt();

		System.out.println("Enter the second number: ");
		double num2 = scanner.nextInt();

		System.out.println("Enter the operator (+, -, * or /): ");
		String operator = scanner.next();

		if (operator.equals("+")) {
			double sum = num1 + num2;
			System.out.println("The sum of " + num1 + " and " + num2 + " is: " + sum);
		} else if (operator.equals("-")) {
			double difference = num1 - num2;
			System.out.println("The difference of " + num1 + " and " + num2 + " is: " + difference);
		} else if (operator.equals("*")){
			double product = num1 * num2; 
			System.out.println("The product of " + num1 + " and " + num2 + " is: " + product);
		} else if (operator.equals("/")){
			if(num2 == 0){
				System.out.println("The quotient is: Undefined (Cannot divide by zero)");
			}else {
				double quotient = (double) num1 / num2;
				System.out.println("The quotient of " + num1 + " and " + num2 + " is: " + quotient);
			}
		} else {
			System.out.println("Invalid operator, select an operator.");
		}

		scanner.close();
	}
}