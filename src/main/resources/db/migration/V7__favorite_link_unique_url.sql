-- A user must not store the same URL twice. A URL column of up to 2048 characters cannot be indexed in utf8mb4
-- (index key limit 3072 bytes), so the unique index is built on a SHA-256 hash of the normalized URL.
-- Normalization (the same in Java, see LinkUrlNormalizer): trim, lower case, strip trailing slashes.
ALTER TABLE favorite_link ADD COLUMN url_hash CHAR(64) NULL;

UPDATE favorite_link SET url_hash = SHA2(LOWER(TRIM(TRAILING '/' FROM TRIM(url))), 256);

-- Remove the duplicates that may already exist: the oldest link stays and takes over the clicks of the others.
UPDATE favorite_link keep
    JOIN (SELECT user_id, url_hash, MIN(id) AS keep_id, SUM(click_count) AS clicks
          FROM favorite_link
          GROUP BY user_id, url_hash
          HAVING COUNT(*) > 1) dup ON dup.keep_id = keep.id
SET keep.click_count = dup.clicks;

DELETE l FROM favorite_link l
    JOIN (SELECT user_id, url_hash, MIN(id) AS keep_id
          FROM favorite_link
          GROUP BY user_id, url_hash
          HAVING COUNT(*) > 1) dup
         ON dup.user_id = l.user_id AND dup.url_hash = l.url_hash AND l.id <> dup.keep_id;

ALTER TABLE favorite_link MODIFY url_hash CHAR(64) NOT NULL;
CREATE UNIQUE INDEX uq_favorite_link_user_url ON favorite_link (user_id, url_hash);
