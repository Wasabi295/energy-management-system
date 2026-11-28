--
-- PostgreSQL database dump
--

\restrict hze6wkRHycDiqhFOUZVSKDlL0SRETcgS3wSTf8IaLOfM7BG6OIkEXPxRwZ5nwUT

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
    max_consumption double precision,
    name character varying(255)
);


ALTER TABLE public.devices OWNER TO postgres;

--
-- Name: hourly_consumption; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.hourly_consumption (
    id uuid NOT NULL,
    device_id uuid NOT NULL,
    energy_kwh double precision NOT NULL,
    hour_start timestamp without time zone NOT NULL,
    measurements integer NOT NULL
);


ALTER TABLE public.hourly_consumption OWNER TO postgres;

--
-- Data for Name: devices; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.devices (id, max_consumption, name) FROM stdin;
\.


--
-- Data for Name: hourly_consumption; Type: TABLE DATA; Schema: public; Owner: postgres
--

COPY public.hourly_consumption (id, device_id, energy_kwh, hour_start, measurements) FROM stdin;
\.


--
-- Name: devices devices_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.devices
    ADD CONSTRAINT devices_pkey PRIMARY KEY (id);


--
-- Name: hourly_consumption hourly_consumption_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.hourly_consumption
    ADD CONSTRAINT hourly_consumption_pkey PRIMARY KEY (id);


--
-- Name: hourly_consumption uk6jsodk4iaapdj0jkvf7egjut9; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.hourly_consumption
    ADD CONSTRAINT uk6jsodk4iaapdj0jkvf7egjut9 UNIQUE (device_id, hour_start);


--
-- PostgreSQL database dump complete
--

\unrestrict hze6wkRHycDiqhFOUZVSKDlL0SRETcgS3wSTf8IaLOfM7BG6OIkEXPxRwZ5nwUT

