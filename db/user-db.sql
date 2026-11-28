--
-- PostgreSQL database dump
--

\restrict 1x3WvauCHjmVNg6opYmRab5WpfEzae5VY174YwXh0dJRsC6UkPoRxY4Ygy7nGB6

-- Dumped from database version 16.15 (Debian 16.15-1.pgdg13+2)
-- Dumped by pg_dump version 16.15 (Debian 16.15-1.pgdg13+2)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    id uuid NOT NULL,
    address character varying(255),
    email character varying(255),
    name character varying(255) NOT NULL,
    password character varying(255) NOT NULL,
    role character varying(255) NOT NULL,
    username character varying(255) NOT NULL
);


ALTER TABLE public.users OWNER TO postgres;

--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id, address, email, name, password, role, username) FROM stdin;
352c7acb-ff59-4fd1-9808-c4109754cc1c	\N	\N	Administrator	$2a$10$bj1toFtdR4BARNEjNbQvyOodl4mVP8.jWXVevR1EboelLisrd2fhq	ADMIN	admin
0cdd1420-5cfe-4785-ba8d-89b83e9479fe	Tokyo.98	Ken@gmail.com	Kaneki	$2a$10$NmMrfmLlA1X24N2YvjdrVeumFv0WxS80OQnsam1sgTPcfja5Dc1AW	CLIENT	ZXCGOUL
c795e26f-b84a-4dc8-9777-847d57fc5d23	Observator	pruteanumarius@vom.hmail	Marius	$2a$10$QgvzUwfZgTF0sQnwJ4RDCuuRE/ft6G8Oam5HjHwtmehreAwpSj7pm	CLIENT	Wasabi295
\.


--
-- Name: users uk_r43af9ap4edm43mmtq01oddj6; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk_r43af9ap4edm43mmtq01oddj6 UNIQUE (username);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- PostgreSQL database dump complete
--

\unrestrict 1x3WvauCHjmVNg6opYmRab5WpfEzae5VY174YwXh0dJRsC6UkPoRxY4Ygy7nGB6

