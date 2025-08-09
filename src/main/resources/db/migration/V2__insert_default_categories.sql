-- Insert default expense categories
INSERT INTO categories (id, name, color, type) VALUES 
(gen_random_uuid(), 'Groceries', '#10b981', 'EXPENSE'),
(gen_random_uuid(), 'Transportation', '#3b82f6', 'EXPENSE'),
(gen_random_uuid(), 'Entertainment', '#8b5cf6', 'EXPENSE'),
(gen_random_uuid(), 'Bills & Utilities', '#ef4444', 'EXPENSE'),
(gen_random_uuid(), 'Shopping', '#f59e0b', 'EXPENSE'),
(gen_random_uuid(), 'Food & Dining', '#22c55e', 'EXPENSE'),
(gen_random_uuid(), 'Healthcare', '#ec4899', 'EXPENSE'),
(gen_random_uuid(), 'Education', '#06b6d4', 'EXPENSE'),
(gen_random_uuid(), 'Travel', '#84cc16', 'EXPENSE'),
(gen_random_uuid(), 'Home & Garden', '#f97316', 'EXPENSE'),
(gen_random_uuid(), 'Insurance', '#6366f1', 'EXPENSE'),
(gen_random_uuid(), 'Personal Care', '#14b8a6', 'EXPENSE'),
(gen_random_uuid(), 'Other', '#6b7280', 'EXPENSE');

-- Insert default income categories
INSERT INTO categories (id, name, color, type) VALUES 
(gen_random_uuid(), 'Salary', '#22c55e', 'INCOME'),
(gen_random_uuid(), 'Freelance', '#3b82f6', 'INCOME'),
(gen_random_uuid(), 'Investment', '#8b5cf6', 'INCOME'),
(gen_random_uuid(), 'Business', '#f59e0b', 'INCOME'),
(gen_random_uuid(), 'Gift', '#ec4899', 'INCOME'),
(gen_random_uuid(), 'Refund', '#06b6d4', 'INCOME'),
(gen_random_uuid(), 'Other Income', '#6b7280', 'INCOME');