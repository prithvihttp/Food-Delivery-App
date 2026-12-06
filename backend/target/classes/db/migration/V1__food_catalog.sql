CREATE TABLE categories (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL UNIQUE,
  slug VARCHAR(140) NOT NULL UNIQUE
);

CREATE TABLE foods (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(180) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  price NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
  rating NUMERIC(2, 1) NOT NULL CHECK (rating BETWEEN 0 AND 5),
  prep_minutes INTEGER NOT NULL CHECK (prep_minutes > 0),
  image_url VARCHAR(1000) NOT NULL,
  is_vegetarian BOOLEAN NOT NULL DEFAULT FALSE,
  available BOOLEAN NOT NULL DEFAULT TRUE,
  category_id BIGINT NOT NULL REFERENCES categories(id)
);

INSERT INTO categories (name, slug) VALUES
  ('Comfort food', 'comfort-food'),
  ('Healthy bowls', 'healthy-bowls'),
  ('Pizza', 'pizza');

INSERT INTO foods (name, description, price, rating, prep_minutes, image_url, is_vegetarian, category_id) VALUES
  ('Truffle mushroom flatbread', 'Wild mushrooms, whipped ricotta, truffle oil and herbs.', 14.90, 4.9, 25, 'https://images.unsplash.com/photo-1579751626657-72bc17010498?auto=format&fit=crop&w=900&q=85', true, 3),
  ('Crispy chicken bao', 'Buttermilk chicken, pickled cucumber, sesame and chilli glaze.', 12.50, 4.8, 20, 'https://images.unsplash.com/photo-1563245372-f21724e3856d?auto=format&fit=crop&w=900&q=85', false, 1),
  ('Green goddess bowl', 'Avocado, edamame, quinoa, greens and lemon tahini.', 13.75, 4.7, 15, 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=900&q=85', true, 2);
