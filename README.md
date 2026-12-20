# Infix to Postfix Calculator

A small Java project that converts infix expressions to **postfix** and **prefix** notation using two stacks, then evaluates the result.

## Features

- Converts infix expressions to postfix and prefix
- Evaluates both forms and prints the result
- Supports `+`, `-`, `*`, `/`, `^` and parentheses
- Handles multi-digit numbers, decimals and negative numbers
- Right-associative exponentiation (`2^3^2 = 2^(3^2)`)
- Error handling for division by zero, invalid characters and unbalanced parentheses

## How It Works

The conversion uses two stacks: an operand stack and an operator stack.

1. Read the next token of the input expression.
2. If it is an operand, push it onto the operand stack.
3. If it is an operator with higher precedence than the operator on top of the operator stack, push it onto the operator stack.
4. Otherwise, perform the **reduce** step until the condition in step 3 holds, then push it.
5. If it is a closing parenthesis, perform the reduce step until the matching opening parenthesis is reached, then discard both parentheses.
6. Repeat until the end of the expression is reached.
7. While the operator stack is not empty, perform the reduce step.
8. The final expression is the only element left on the operand stack.

**Reduce step:** pop one operator and two operands (`a`, `b`), combine them, and push the result back onto the operand stack:

| Target  | Combined result |
|---------|-----------------|
| Postfix | `a b op`        |
| Prefix  | `op a b`        |

### Evaluation

- **Postfix:** scan left to right, push numbers, and apply each operator to the top two values.
- **Prefix:** scan right to left, push numbers, and apply each operator to the top two values.

## Usage

Requires JDK 8 or newer.

```bash
javac Calculator.java
java Calculator
```

## Example

```
=== Postfix / Prefix Calculator ===
Operators: + - * / ^ and parentheses | Type 'exit' to quit

Infix expression: (12+3)*2-8/4
Postfix : 12 3 + 2 * 8 4 / -
Prefix  : - * + 12 3 2 / 8 4
Result (Postfix) = 28
Result (Prefix)  = 28

Infix expression: 10/0
Postfix : 10 0 /
Prefix  : / 10 0
Error: Division by zero.
```

## Operator Precedence

| Operator | Precedence | Associativity |
|----------|------------|---------------|
| `^`      | 3          | Right         |
| `*` `/`  | 2          | Left          |
| `+` `-`  | 1          | Left          |

## Project Structure

```
.
├── Calculator.java
└── README.md
```

## License

This project is released under the MIT License.
