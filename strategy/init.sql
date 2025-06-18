CREATE TABLE deliveries (
  match_id integer NOT NULL,
  over_number smallint NOT NULL,
  delivery_number smallint NOT NULL,
  batter text NOT NULL,
  bowler text NOT NULL,
  bat_runs smallint NOT NULL,
  charged_runs smallint NOT NULL,
  ball_faced boolean NOT NULL,
  legal boolean NOT NULL,
  dot boolean NOT NULL,
  dismissal boolean NOT NULL,
  PRIMARY KEY (match_id, over_number, delivery_number)
);
\copy deliveries FROM '/docker-entrypoint-initdb.d/deliveries.csv' WITH (FORMAT csv)
