--
-- PostgreSQL database dump
--

\restrict IMayzyIrvV6s5ODQobcMNKLZPEYd21qggfeheXma9PTxSvZdDBzz6HFG2KDw8Z9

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
-- Name: devices; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.devices (
    id uuid NOT NULL,
    address character varying(255),
    description character varying(255),
    max_consumption double precision NOT NULL,
    name character varying(255) NOT NULL,
    user_id uuid
);


ALTER TABLE public.devices OWNER TO postgres;

--
-- Name: users; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.users (
    id uuid NOT NULL
);


ALTER TABLE public.users OWNER TO postgres;

--
-- Data for Name: devices; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.devices (id, address, description, max_consumption, name, user_id) FROM stdin;
d51dabe3-8e1e-45d9-919c-d9b44941067c	NAND	PERSONALcOMPUCTER	4	PC	\N
adc81c13-540a-4bae-a016-5429b01e2dbb	observator	ROUTER	2	Wasabi's device	c795e26f-b84a-4dc8-9777-847d57fc5d23
d35b9835-d093-4a33-9a5a-0aaf30a897d6	dorobantilor	router	1	Router	0cdd1420-5cfe-4785-ba8d-89b83e9479fe
\.


--
-- Data for Name: users; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.users (id) FROM stdin;
0cdd1420-5cfe-4785-ba8d-89b83e9479fe
c795e26f-b84a-4dc8-9777-847d57fc5d23
\.


--
-- Name: devices devices_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.devices
    ADD CONSTRAINT devices_pkey PRIMARY KEY (id);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: devices fkrfbri1ymrwywdydc4dgywe1bt; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.devices
    ADD CONSTRAINT fkrfbri1ymrwywdydc4dgywe1bt FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- PostgreSQL database dump complete
--

\unrestrict IMayzyIrvV6s5ODQobcMNKLZPEYd21qggfeheXma9PTxSvZdDBzz6HFG2KDw8Z9

