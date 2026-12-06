insert into author (name) values
                              ('J. R. R. Tolkien'),
                              ('George Orwell'),
                              ('Agatha Christie'),
                              ('Frank Herbert');

insert into author_profile (author_id, bio, website) values
                                                         (1, 'English writer and philologist, author of The Lord of the Rings.', 'https://www.tolkienestate.com'),
                                                         (2, 'English novelist and essayist, known for his critique of totalitarianism.', 'https://www.orwellfoundation.com'),
                                                         (3, 'English writer, best known for her detective novels.', 'https://www.agathachristie.com');

insert into book (title, published_year, author_id) values
                                                        ('The Hobbit', 1937, 1),
                                                        ('The Lord of the Rings', 1954, 1),
                                                        ('Nineteen Eighty-Four', 1949, 2),
                                                        ('Animal Farm', 1945, 2),
                                                        ('Murder on the Orient Express', 1934, 3),
                                                        ('And Then There Were None', 1939, 3),
                                                        ('Dune', 1965, 4);

insert into genre (name) values
                             ('Fantasy'),
                             ('Science Fiction'),
                             ('Dystopia'),
                             ('Mystery'),
                             ('Satire'),
                             ('Classic');

insert into book_genre (book_id, genre_id) values
                                               (1, 1), (1, 6),
                                               (2, 1), (2, 6),
                                               (3, 3), (3, 2), (3, 6),
                                               (4, 5), (4, 3),
                                               (5, 4),
                                               (6, 4), (6, 6),
                                               (7, 2);
