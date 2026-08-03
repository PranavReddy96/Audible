-- ========================================
-- AUDIBLE - SAMPLE DATA INSERT SCRIPT
-- ========================================
-- Run this after Hibernate creates the schema
-- Database: audible

USE audible;

-- ========================================
-- 1. INSERT AUTHORS
-- ========================================
INSERT INTO authors (name, biography, email) VALUES
('Matt Haig', 'Matt Haig is an English author and journalist. He has written both fiction and non-fiction books.', 'matt@example.com'),
('Andy Weir', 'Andy Weir is an American novelist whose debut novel The Martian was later adapted into a film.', 'andy@example.com'),
('Delia Owens', 'Delia Owens is an American author, zoologist, and conservationist.', 'delia@example.com'),
('James Clear', 'James Clear is an author and speaker focused on habits, decision making, and continuous improvement.', 'james@example.com'),
('Tara Westover', 'Tara Westover is an American memoirist, essayist and historian.', 'tara@example.com'),
('Yuval Noah Harari', 'Yuval Noah Harari is an Israeli public intellectual, historian and professor.', 'yuval@example.com'),
('Alex Michaelides', 'Alex Michaelides is a bestselling British-Cypriot author and screenwriter.', 'alex@example.com'),
('Gillian Flynn', 'Gillian Flynn is an American author and screenwriter.', 'gillian@example.com'),
('Frank Herbert', 'Frank Herbert was an American science fiction author best known for the Dune series.', 'frank@example.com'),
('Stephen R. Covey', 'Stephen Covey was an American educator, author, businessman, and keynote speaker.', 'stephen@example.com'),
('Daniel Kahneman', 'Daniel Kahneman is an Israeli-American psychologist and economist.', 'daniel@example.com');

-- ========================================
-- 2. INSERT AUDIOBOOKS
-- ========================================
INSERT INTO audiobooks (title, narrator, price, average_rating, description, cover_image_url, sample_url, audio_url, author_id) VALUES
-- Fiction
('The Midnight Library', 'Carey Mulligan', 14.99, 4.5, 
 'Between life and death there is a library. When Nora Seed finds herself in the Midnight Library, she has a chance to make things right.', 
 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3', 1),

('Project Hail Mary', 'Ray Porter', 19.99, 4.8, 
 'Ryland Grace wakes up on a spaceship with no memory of why he is there. His crewmates are dead and he is millions of miles from home.', 
 'https://images.unsplash.com/photo-1614732414444-096e5f1122d5?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3', 2),

('Where the Crawdads Sing', 'Cassandra Campbell', 16.99, 4.7, 
 'For years, rumors of the "Marsh Girl" have haunted Barkley Cove, a quiet town on the North Carolina coast.', 
 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3', 3),

-- Non-Fiction
('Atomic Habits', 'James Clear', 12.99, 4.9, 
 'No matter your goals, Atomic Habits offers a proven framework for improving every day.', 
 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3', 4),

('Educated', 'Julia Whelan', 15.99, 4.6, 
 'A memoir about a young girl who, kept out of school, leaves her survivalist family and goes on to earn a PhD from Cambridge.', 
 'https://images.unsplash.com/photo-1481627834876-b7833e8f5570?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3', 5),

('Sapiens', 'Derek Perkins', 18.99, 4.7, 
 'A brief history of humankind from the Stone Age to the modern age.', 
 'https://images.unsplash.com/photo-1589998059171-988d887df646?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3', 6),

-- Mystery/Thriller
('The Silent Patient', 'Jack Hawkins & Louise Brealey', 13.99, 4.5, 
 'Alicia Berenson murdered her husband and then never spoke another word. A criminal psychotherapist is determined to uncover the truth.', 
 'https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3', 7),

('Gone Girl', 'Julia Whelan & Kirby Heyborne', 17.99, 4.4, 
 'On the morning of his fifth wedding anniversary, Nick Dunne reports that his wife, Amy, has gone missing.', 
 'https://images.unsplash.com/photo-1524578271613-d550eacf6090?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3', 8),

-- Science Fiction
('Dune', 'Scott Brick', 21.99, 4.8, 
 'Set on the desert planet Arrakis, Dune is the story of Paul Atreides and his journey to avenge his family.', 
 'https://images.unsplash.com/photo-1518770660439-4636190af475?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3', 9),

('The Martian', 'R.C. Bray', 14.99, 4.9, 
 'Six days ago, astronaut Mark Watney became one of the first people to walk on Mars. Now, he is sure he will be the first person to die there.', 
 'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3', 2),

-- Self-Help
('The 7 Habits of Highly Effective People', 'Stephen R. Covey', 16.99, 4.6, 
 'One of the most inspiring and impactful books ever written, The 7 Habits has captivated readers for 25 years.', 
 'https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-11.mp3', 10),

('Thinking, Fast and Slow', 'Patrick Egan', 19.99, 4.7, 
 'A groundbreaking tour of the mind that explains the two systems that drive the way we think.', 
 'https://images.unsplash.com/photo-1580894894513-541e068a3e2b?w=400', 
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3',
 'https://www.soundhelix.com/examples/mp3/SoundHelix-Song-12.mp3', 11);

-- ========================================
-- 3. INSERT CUSTOMERS
-- ========================================
-- Password for all: Test@123 (BCrypt hash)
INSERT INTO customers (full_name, email, username, password_hash) VALUES
('John Doe', 'john.doe@example.com', 'johndoe', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
('Jane Smith', 'jane.smith@example.com', 'janesmith', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
('Alice Johnson', 'alice.j@example.com', 'alicej', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
('Bob Williams', 'bob.w@example.com', 'bobw', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'),
('Test User', 'test@audible.com', 'testuser', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

-- ========================================
-- 4. INSERT PAYMENT CARDS
-- ========================================
INSERT INTO payment_cards (customer_id, tokenized_number, masked_pan, holder_name, expires_on, card_type) VALUES
(1, '4532123456789012', '**** **** **** 9012', 'John Doe', '2026-12-31', 'VISA'),
(1, '5425233430109903', '**** **** **** 9903', 'John Doe', '2027-06-30', 'MASTERCARD'),
(2, '4916338506082832', '**** **** **** 2832', 'Jane Smith', '2026-09-30', 'VISA'),
(5, '4024007134564842', '**** **** **** 4842', 'Test User', '2028-03-31', 'VISA');

-- ========================================
-- 5. INSERT CARTS
-- ========================================
INSERT INTO carts (customer_id) VALUES (1), (2);

-- ========================================
-- 6. INSERT CART ITEMS
-- ========================================
INSERT INTO cart_items (cart_id, audiobook_id, price_snapshot) VALUES
(1, 1, 14.99),  -- John Doe: The Midnight Library
(1, 4, 12.99),  -- John Doe: Atomic Habits
(1, 7, 13.99),  -- John Doe: The Silent Patient
(2, 2, 19.99),  -- Jane Smith: Project Hail Mary
(2, 6, 18.99);  -- Jane Smith: Sapiens

-- ========================================
-- 7. INSERT LIBRARY ENTRIES
-- ========================================
INSERT INTO library_entries (customer_id, audiobook_id, purchased_at, progress_seconds) VALUES
(1, 10, DATE_SUB(NOW(), INTERVAL 30 DAY), 0),      -- John: The Martian
(1, 5, DATE_SUB(NOW(), INTERVAL 15 DAY), 1200),    -- John: Educated (20 min progress)
(1, 11, DATE_SUB(NOW(), INTERVAL 7 DAY), 0),       -- John: 7 Habits
(2, 3, DATE_SUB(NOW(), INTERVAL 20 DAY), 3600),    -- Jane: Crawdads Sing (1 hour)
(2, 9, DATE_SUB(NOW(), INTERVAL 10 DAY), 0),       -- Jane: Dune
(5, 4, DATE_SUB(NOW(), INTERVAL 5 DAY), 600),      -- Test User: Atomic Habits (10 min)
(5, 12, DATE_SUB(NOW(), INTERVAL 2 DAY), 0);       -- Test User: Thinking Fast

-- ========================================
-- 8. INSERT PAYMENT TRANSACTIONS
-- ========================================
INSERT INTO payment_transactions (customer_id, amount, discount_applied, status, created_at) VALUES
(1, 44.97, 0.00, 'SUCCESS', DATE_SUB(NOW(), INTERVAL 30 DAY)),
(2, 34.98, 0.00, 'SUCCESS', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(5, 32.98, 0.00, 'SUCCESS', DATE_SUB(NOW(), INTERVAL 5 DAY));

-- ========================================
-- VERIFICATION
-- ========================================
SELECT 'Data inserted successfully!' as Status;

SELECT 'Authors' as Entity, COUNT(*) as Count FROM authors
UNION ALL SELECT 'Customers', COUNT(*) FROM customers
UNION ALL SELECT 'Audiobooks', COUNT(*) FROM audiobooks
UNION ALL SELECT 'Payment Cards', COUNT(*) FROM payment_cards
UNION ALL SELECT 'Carts', COUNT(*) FROM carts
UNION ALL SELECT 'Cart Items', COUNT(*) FROM cart_items
UNION ALL SELECT 'Library Entries', COUNT(*) FROM library_entries
UNION ALL SELECT 'Transactions', COUNT(*) FROM payment_transactions;
