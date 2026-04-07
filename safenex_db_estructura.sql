--
-- PostgreSQL database dump
--

\restrict IWYA2GdvXfvQAcKq8jIFplfc8YfAgSeVNtlJy9lvAh5Hy8GXeBNWC7GYCd7G8nb

-- Dumped from database version 17.9
-- Dumped by pg_dump version 18.3

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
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
-- Name: cajas; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cajas (
    id_caja integer NOT NULL,
    fecha_apertura timestamp without time zone DEFAULT now(),
    fecha_cierre timestamp without time zone,
    monto_apertura numeric DEFAULT 0,
    monto_cierre_real numeric,
    monto_cierre_sistema numeric,
    diferencia numeric,
    estado character varying(20) DEFAULT 'ABIERTA'::character varying,
    id_usuario integer
);


ALTER TABLE public.cajas OWNER TO postgres;

--
-- Name: cajas_id_caja_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cajas_id_caja_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cajas_id_caja_seq OWNER TO postgres;

--
-- Name: cajas_id_caja_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.cajas_id_caja_seq OWNED BY public.cajas.id_caja;


--
-- Name: clientes; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.clientes (
    id_cliente integer NOT NULL,
    ruc_cedula character varying(20) DEFAULT NULL::character varying,
    nombre character varying(100) DEFAULT NULL::character varying,
    apellido character varying(50) DEFAULT NULL::character varying,
    telefono character varying(20) DEFAULT NULL::character varying,
    direccion text,
    id_rol integer DEFAULT 1,
    creado_en timestamp without time zone DEFAULT now(),
    actualizado_en timestamp without time zone DEFAULT now(),
    creado_por character varying(50),
    actualizado_por character varying(50)
);


ALTER TABLE public.clientes OWNER TO postgres;

--
-- Name: clientes_id_cliente_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.clientes_id_cliente_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.clientes_id_cliente_seq OWNER TO postgres;

--
-- Name: clientes_id_cliente_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.clientes_id_cliente_seq OWNED BY public.clientes.id_cliente;


--
-- Name: comisiones; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.comisiones (
    id_comision integer NOT NULL,
    id_venta integer,
    id_vendedor integer,
    porcentaje numeric(5,2),
    monto_venta numeric(18,2),
    comision_gs numeric(18,2),
    fecha timestamp without time zone DEFAULT now(),
    pagado boolean DEFAULT false,
    fecha_pago timestamp without time zone,
    estado character varying(30) DEFAULT 'ACTIVA'::character varying
);


ALTER TABLE public.comisiones OWNER TO postgres;

--
-- Name: comisiones_id_comision_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.comisiones_id_comision_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.comisiones_id_comision_seq OWNER TO postgres;

--
-- Name: comisiones_id_comision_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.comisiones_id_comision_seq OWNED BY public.comisiones.id_comision;


--
-- Name: compras; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.compras (
    id_compra integer NOT NULL,
    fecha timestamp without time zone DEFAULT now(),
    id_proveedor integer,
    total_gs double precision NOT NULL,
    tipo_pago character varying(20) DEFAULT 'EFECTIVO'::character varying,
    estado character varying(20) DEFAULT 'FINALIZADA'::character varying,
    id_usuario integer,
    observacion text,
    creado_en timestamp without time zone DEFAULT now(),
    estado_pago character varying(20) DEFAULT 'PAGADO'::character varying,
    saldo_pendiente numeric DEFAULT 0
);


ALTER TABLE public.compras OWNER TO postgres;

--
-- Name: compras_id_compra_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.compras_id_compra_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.compras_id_compra_seq OWNER TO postgres;

--
-- Name: compras_id_compra_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.compras_id_compra_seq OWNED BY public.compras.id_compra;


--
-- Name: config_precios; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.config_precios (
    id_config integer NOT NULL,
    margen_base numeric(5,2) DEFAULT 45.00 NOT NULL,
    margen_minimo numeric(5,2) DEFAULT 10.00 NOT NULL
);


ALTER TABLE public.config_precios OWNER TO postgres;

--
-- Name: config_precios_id_config_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.config_precios_id_config_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.config_precios_id_config_seq OWNER TO postgres;

--
-- Name: config_precios_id_config_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.config_precios_id_config_seq OWNED BY public.config_precios.id_config;


--
-- Name: cuentas_banco; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.cuentas_banco (
    id_cuenta integer NOT NULL,
    banco character varying(100) NOT NULL,
    numero_cuenta character varying(50),
    tipo_cuenta character varying(30),
    titular character varying(100),
    saldo_inicial numeric DEFAULT 0,
    activo boolean DEFAULT true,
    creado_en timestamp without time zone DEFAULT now()
);


ALTER TABLE public.cuentas_banco OWNER TO postgres;

--
-- Name: cuentas_banco_id_cuenta_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.cuentas_banco_id_cuenta_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cuentas_banco_id_cuenta_seq OWNER TO postgres;

--
-- Name: cuentas_banco_id_cuenta_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.cuentas_banco_id_cuenta_seq OWNED BY public.cuentas_banco.id_cuenta;


--
-- Name: detalle_compras; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.detalle_compras (
    id_detalle integer NOT NULL,
    id_compra integer,
    id_producto integer,
    cantidad integer NOT NULL,
    precio_unitario double precision NOT NULL,
    subtotal double precision NOT NULL
);


ALTER TABLE public.detalle_compras OWNER TO postgres;

--
-- Name: detalle_compras_id_detalle_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.detalle_compras_id_detalle_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.detalle_compras_id_detalle_seq OWNER TO postgres;

--
-- Name: detalle_compras_id_detalle_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.detalle_compras_id_detalle_seq OWNED BY public.detalle_compras.id_detalle;


--
-- Name: detalle_devoluciones; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.detalle_devoluciones (
    id_detalle integer NOT NULL,
    id_devolucion integer,
    id_producto integer,
    cantidad_devuelta integer NOT NULL,
    precio_unitario double precision NOT NULL,
    subtotal double precision NOT NULL,
    creado_en timestamp without time zone DEFAULT now()
);


ALTER TABLE public.detalle_devoluciones OWNER TO postgres;

--
-- Name: detalle_devoluciones_id_detalle_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.detalle_devoluciones_id_detalle_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.detalle_devoluciones_id_detalle_seq OWNER TO postgres;

--
-- Name: detalle_devoluciones_id_detalle_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.detalle_devoluciones_id_detalle_seq OWNED BY public.detalle_devoluciones.id_detalle;


--
-- Name: detalle_presupuestos; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.detalle_presupuestos (
    id_detalle integer NOT NULL,
    id_presupuesto integer,
    id_producto integer,
    cantidad integer NOT NULL,
    precio_unitario numeric NOT NULL,
    subtotal numeric NOT NULL
);


ALTER TABLE public.detalle_presupuestos OWNER TO postgres;

--
-- Name: detalle_presupuestos_id_detalle_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.detalle_presupuestos_id_detalle_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.detalle_presupuestos_id_detalle_seq OWNER TO postgres;

--
-- Name: detalle_presupuestos_id_detalle_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.detalle_presupuestos_id_detalle_seq OWNED BY public.detalle_presupuestos.id_detalle;


--
-- Name: detalle_ventas; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.detalle_ventas (
    id_detalle integer NOT NULL,
    id_venta integer,
    id_producto integer,
    cantidad integer,
    precio_unitario numeric(18,2) DEFAULT NULL::numeric,
    subtotal numeric(18,2) DEFAULT NULL::numeric
);


ALTER TABLE public.detalle_ventas OWNER TO postgres;

--
-- Name: detalle_ventas_id_detalle_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.detalle_ventas_id_detalle_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.detalle_ventas_id_detalle_seq OWNER TO postgres;

--
-- Name: detalle_ventas_id_detalle_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.detalle_ventas_id_detalle_seq OWNED BY public.detalle_ventas.id_detalle;


--
-- Name: devoluciones; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.devoluciones (
    id_devolucion integer NOT NULL,
    id_venta integer,
    fecha timestamp without time zone DEFAULT now(),
    tipo_devolucion character varying(20) DEFAULT 'PARCIAL'::character varying,
    motivo text,
    metodo_reembolso character varying(20),
    total_devuelto double precision DEFAULT 0,
    id_usuario integer,
    creado_en timestamp without time zone DEFAULT now()
);


ALTER TABLE public.devoluciones OWNER TO postgres;

--
-- Name: devoluciones_id_devolucion_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.devoluciones_id_devolucion_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.devoluciones_id_devolucion_seq OWNER TO postgres;

--
-- Name: devoluciones_id_devolucion_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.devoluciones_id_devolucion_seq OWNED BY public.devoluciones.id_devolucion;


--
-- Name: gastos; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.gastos (
    id_gasto integer NOT NULL,
    fecha timestamp without time zone DEFAULT now(),
    categoria character varying(50),
    descripcion text,
    monto numeric NOT NULL,
    id_usuario integer,
    id_caja integer
);


ALTER TABLE public.gastos OWNER TO postgres;

--
-- Name: gastos_id_gasto_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.gastos_id_gasto_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.gastos_id_gasto_seq OWNER TO postgres;

--
-- Name: gastos_id_gasto_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.gastos_id_gasto_seq OWNED BY public.gastos.id_gasto;


--
-- Name: monedas; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.monedas (
    id_moneda integer NOT NULL,
    nombre character varying(20) DEFAULT NULL::character varying,
    cotizacion numeric(18,2) DEFAULT NULL::numeric,
    simbolo character varying(5)
);


ALTER TABLE public.monedas OWNER TO postgres;

--
-- Name: monedas_id_moneda_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.monedas_id_moneda_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.monedas_id_moneda_seq OWNER TO postgres;

--
-- Name: monedas_id_moneda_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.monedas_id_moneda_seq OWNED BY public.monedas.id_moneda;


--
-- Name: movimientos_banco; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.movimientos_banco (
    id_movimiento integer NOT NULL,
    fecha timestamp without time zone DEFAULT now(),
    tipo character varying(20),
    concepto character varying(50),
    descripcion text,
    monto numeric NOT NULL,
    id_referencia integer,
    id_usuario integer,
    creado_en timestamp without time zone DEFAULT now(),
    id_cuenta integer
);


ALTER TABLE public.movimientos_banco OWNER TO postgres;

--
-- Name: movimientos_banco_id_movimiento_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.movimientos_banco_id_movimiento_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.movimientos_banco_id_movimiento_seq OWNER TO postgres;

--
-- Name: movimientos_banco_id_movimiento_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.movimientos_banco_id_movimiento_seq OWNED BY public.movimientos_banco.id_movimiento;


--
-- Name: movimientos_caja; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.movimientos_caja (
    id_movimiento integer NOT NULL,
    id_caja integer,
    tipo character varying(20),
    concepto character varying(50),
    descripcion text,
    monto numeric NOT NULL,
    id_referencia integer,
    id_usuario integer,
    creado_en timestamp without time zone DEFAULT now()
);


ALTER TABLE public.movimientos_caja OWNER TO postgres;

--
-- Name: movimientos_caja_id_movimiento_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.movimientos_caja_id_movimiento_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.movimientos_caja_id_movimiento_seq OWNER TO postgres;

--
-- Name: movimientos_caja_id_movimiento_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.movimientos_caja_id_movimiento_seq OWNED BY public.movimientos_caja.id_movimiento;


--
-- Name: pagos_compra; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.pagos_compra (
    id_pago integer NOT NULL,
    id_compra integer,
    monto numeric NOT NULL,
    tipo_pago character varying(20) NOT NULL,
    fecha timestamp without time zone DEFAULT now(),
    id_usuario integer,
    observacion text
);


ALTER TABLE public.pagos_compra OWNER TO postgres;

--
-- Name: pagos_compra_id_pago_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.pagos_compra_id_pago_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.pagos_compra_id_pago_seq OWNER TO postgres;

--
-- Name: pagos_compra_id_pago_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.pagos_compra_id_pago_seq OWNED BY public.pagos_compra.id_pago;


--
-- Name: pagos_credito; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.pagos_credito (
    id_pago integer NOT NULL,
    id_venta integer NOT NULL,
    fecha_pago timestamp without time zone DEFAULT now(),
    monto_pagado numeric(18,2) NOT NULL,
    tipo_pago character varying(20) DEFAULT 'EFECTIVO'::character varying,
    observacion character varying(255),
    registrado_por character varying(50),
    creado_en timestamp without time zone DEFAULT now()
);


ALTER TABLE public.pagos_credito OWNER TO postgres;

--
-- Name: pagos_credito_id_pago_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.pagos_credito_id_pago_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.pagos_credito_id_pago_seq OWNER TO postgres;

--
-- Name: pagos_credito_id_pago_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.pagos_credito_id_pago_seq OWNED BY public.pagos_credito.id_pago;


--
-- Name: precio_por_rol; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.precio_por_rol (
    id_precio integer NOT NULL,
    id_producto integer NOT NULL,
    id_rol integer NOT NULL,
    precio_especial integer,
    modo character varying(10) DEFAULT 'FIJO'::character varying NOT NULL,
    descuento_override numeric(5,2) DEFAULT NULL::numeric,
    creado_en timestamp without time zone DEFAULT now(),
    actualizado_en timestamp without time zone DEFAULT now(),
    creado_por character varying(50),
    actualizado_por character varying(50),
    CONSTRAINT precio_por_rol_modo_check CHECK (((modo)::text = ANY ((ARRAY['FIJO'::character varying, 'PORC'::character varying])::text[])))
);


ALTER TABLE public.precio_por_rol OWNER TO postgres;

--
-- Name: precio_por_rol_id_precio_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.precio_por_rol_id_precio_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.precio_por_rol_id_precio_seq OWNER TO postgres;

--
-- Name: precio_por_rol_id_precio_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.precio_por_rol_id_precio_seq OWNED BY public.precio_por_rol.id_precio;


--
-- Name: presupuestos; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.presupuestos (
    id_presupuesto integer NOT NULL,
    fecha timestamp without time zone DEFAULT now(),
    id_cliente integer,
    total_gs numeric DEFAULT 0,
    descuento_gs numeric DEFAULT 0,
    tipo_pago character varying(20),
    estado character varying(20) DEFAULT 'PENDIENTE'::character varying,
    id_usuario integer,
    id_vendedor integer,
    observacion text,
    creado_en timestamp without time zone DEFAULT now()
);


ALTER TABLE public.presupuestos OWNER TO postgres;

--
-- Name: presupuestos_id_presupuesto_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.presupuestos_id_presupuesto_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.presupuestos_id_presupuesto_seq OWNER TO postgres;

--
-- Name: presupuestos_id_presupuesto_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.presupuestos_id_presupuesto_seq OWNED BY public.presupuestos.id_presupuesto;


--
-- Name: productos; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.productos (
    id_producto integer NOT NULL,
    codigo_barra character varying(50) DEFAULT NULL::character varying,
    nombre character varying(100) NOT NULL,
    precio_compra bigint,
    precio_venta bigint,
    stock integer DEFAULT 0,
    categoria character varying(50) DEFAULT NULL::character varying,
    marca character varying(20) DEFAULT NULL::character varying,
    creado_en timestamp without time zone DEFAULT now(),
    actualizado_en timestamp without time zone DEFAULT now(),
    creado_por character varying(50),
    actualizado_por character varying(50)
);


ALTER TABLE public.productos OWNER TO postgres;

--
-- Name: productos_id_producto_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.productos_id_producto_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.productos_id_producto_seq OWNER TO postgres;

--
-- Name: productos_id_producto_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.productos_id_producto_seq OWNED BY public.productos.id_producto;


--
-- Name: proveedores; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.proveedores (
    id_proveedor integer NOT NULL,
    nombre character varying(100) NOT NULL,
    ruc character varying(20),
    telefono character varying(20),
    direccion character varying(150),
    activo boolean DEFAULT true,
    creado_en timestamp without time zone DEFAULT now(),
    creado_por character varying(100),
    sesion_creacion integer,
    actualizado_en timestamp without time zone,
    actualizado_por character varying(100),
    sesion_actualizacion integer
);


ALTER TABLE public.proveedores OWNER TO postgres;

--
-- Name: proveedores_id_proveedor_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.proveedores_id_proveedor_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.proveedores_id_proveedor_seq OWNER TO postgres;

--
-- Name: proveedores_id_proveedor_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.proveedores_id_proveedor_seq OWNED BY public.proveedores.id_proveedor;


--
-- Name: rol_cliente; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.rol_cliente (
    id_rol integer NOT NULL,
    nombre_rol character varying(50) NOT NULL,
    descripcion character varying(150) DEFAULT NULL::character varying,
    descuento_porcentaje numeric(5,2) DEFAULT 0.00
);


ALTER TABLE public.rol_cliente OWNER TO postgres;

--
-- Name: rol_cliente_id_rol_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.rol_cliente_id_rol_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.rol_cliente_id_rol_seq OWNER TO postgres;

--
-- Name: rol_cliente_id_rol_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.rol_cliente_id_rol_seq OWNED BY public.rol_cliente.id_rol;


--
-- Name: usuarios; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.usuarios (
    id_usuario integer NOT NULL,
    nombre_completo character varying(100) DEFAULT NULL::character varying,
    usuario character varying(50) NOT NULL,
    password character varying(255) NOT NULL,
    rol character varying(20) DEFAULT 'Vendedor'::character varying
);


ALTER TABLE public.usuarios OWNER TO postgres;

--
-- Name: usuarios_id_usuario_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.usuarios_id_usuario_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.usuarios_id_usuario_seq OWNER TO postgres;

--
-- Name: usuarios_id_usuario_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.usuarios_id_usuario_seq OWNED BY public.usuarios.id_usuario;


--
-- Name: vendedores; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.vendedores (
    id_vendedor integer NOT NULL,
    documento character varying(20) DEFAULT NULL::character varying,
    nombre character varying(100) NOT NULL,
    apellido character varying(50) DEFAULT NULL::character varying,
    telefono character varying(20) DEFAULT NULL::character varying,
    direccion text,
    comision_pct character varying(10) DEFAULT NULL::character varying,
    email character varying(100) DEFAULT NULL::character varying,
    activo boolean DEFAULT true,
    creado_en timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    actualizado_en timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    creado_por character varying(50),
    actualizado_por character varying(50)
);


ALTER TABLE public.vendedores OWNER TO postgres;

--
-- Name: vendedores_id_vendedor_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.vendedores_id_vendedor_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.vendedores_id_vendedor_seq OWNER TO postgres;

--
-- Name: vendedores_id_vendedor_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.vendedores_id_vendedor_seq OWNED BY public.vendedores.id_vendedor;


--
-- Name: ventas; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.ventas (
    id_venta integer NOT NULL,
    fecha timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    id_cliente integer,
    total_gs numeric(18,2) DEFAULT NULL::numeric,
    tipo_pago character varying(20) DEFAULT NULL::character varying,
    creado_por character varying(50),
    actualizado_en timestamp without time zone DEFAULT now(),
    actualizado_por character varying(50),
    creado_en timestamp without time zone DEFAULT now(),
    id_usuario integer,
    id_vendedor integer,
    estado character varying(20) DEFAULT 'FINALIZADA'::character varying,
    descuento_gs numeric(18,2) DEFAULT 0,
    dias_credito integer DEFAULT 0,
    fecha_vencimiento timestamp without time zone,
    estado_pago character varying(20) DEFAULT 'PAGADO'::character varying,
    estado_devolucion character varying(20) DEFAULT 'NINGUNA'::character varying
);


ALTER TABLE public.ventas OWNER TO postgres;

--
-- Name: ventas_id_venta_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.ventas_id_venta_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.ventas_id_venta_seq OWNER TO postgres;

--
-- Name: ventas_id_venta_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.ventas_id_venta_seq OWNED BY public.ventas.id_venta;


--
-- Name: cajas id_caja; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cajas ALTER COLUMN id_caja SET DEFAULT nextval('public.cajas_id_caja_seq'::regclass);


--
-- Name: clientes id_cliente; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.clientes ALTER COLUMN id_cliente SET DEFAULT nextval('public.clientes_id_cliente_seq'::regclass);


--
-- Name: comisiones id_comision; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.comisiones ALTER COLUMN id_comision SET DEFAULT nextval('public.comisiones_id_comision_seq'::regclass);


--
-- Name: compras id_compra; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.compras ALTER COLUMN id_compra SET DEFAULT nextval('public.compras_id_compra_seq'::regclass);


--
-- Name: config_precios id_config; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.config_precios ALTER COLUMN id_config SET DEFAULT nextval('public.config_precios_id_config_seq'::regclass);


--
-- Name: cuentas_banco id_cuenta; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cuentas_banco ALTER COLUMN id_cuenta SET DEFAULT nextval('public.cuentas_banco_id_cuenta_seq'::regclass);


--
-- Name: detalle_compras id_detalle; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_compras ALTER COLUMN id_detalle SET DEFAULT nextval('public.detalle_compras_id_detalle_seq'::regclass);


--
-- Name: detalle_devoluciones id_detalle; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_devoluciones ALTER COLUMN id_detalle SET DEFAULT nextval('public.detalle_devoluciones_id_detalle_seq'::regclass);


--
-- Name: detalle_presupuestos id_detalle; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_presupuestos ALTER COLUMN id_detalle SET DEFAULT nextval('public.detalle_presupuestos_id_detalle_seq'::regclass);


--
-- Name: detalle_ventas id_detalle; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_ventas ALTER COLUMN id_detalle SET DEFAULT nextval('public.detalle_ventas_id_detalle_seq'::regclass);


--
-- Name: devoluciones id_devolucion; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.devoluciones ALTER COLUMN id_devolucion SET DEFAULT nextval('public.devoluciones_id_devolucion_seq'::regclass);


--
-- Name: gastos id_gasto; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.gastos ALTER COLUMN id_gasto SET DEFAULT nextval('public.gastos_id_gasto_seq'::regclass);


--
-- Name: monedas id_moneda; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.monedas ALTER COLUMN id_moneda SET DEFAULT nextval('public.monedas_id_moneda_seq'::regclass);


--
-- Name: movimientos_banco id_movimiento; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.movimientos_banco ALTER COLUMN id_movimiento SET DEFAULT nextval('public.movimientos_banco_id_movimiento_seq'::regclass);


--
-- Name: movimientos_caja id_movimiento; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.movimientos_caja ALTER COLUMN id_movimiento SET DEFAULT nextval('public.movimientos_caja_id_movimiento_seq'::regclass);


--
-- Name: pagos_compra id_pago; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pagos_compra ALTER COLUMN id_pago SET DEFAULT nextval('public.pagos_compra_id_pago_seq'::regclass);


--
-- Name: pagos_credito id_pago; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pagos_credito ALTER COLUMN id_pago SET DEFAULT nextval('public.pagos_credito_id_pago_seq'::regclass);


--
-- Name: precio_por_rol id_precio; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.precio_por_rol ALTER COLUMN id_precio SET DEFAULT nextval('public.precio_por_rol_id_precio_seq'::regclass);


--
-- Name: presupuestos id_presupuesto; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.presupuestos ALTER COLUMN id_presupuesto SET DEFAULT nextval('public.presupuestos_id_presupuesto_seq'::regclass);


--
-- Name: productos id_producto; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.productos ALTER COLUMN id_producto SET DEFAULT nextval('public.productos_id_producto_seq'::regclass);


--
-- Name: proveedores id_proveedor; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proveedores ALTER COLUMN id_proveedor SET DEFAULT nextval('public.proveedores_id_proveedor_seq'::regclass);


--
-- Name: rol_cliente id_rol; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.rol_cliente ALTER COLUMN id_rol SET DEFAULT nextval('public.rol_cliente_id_rol_seq'::regclass);


--
-- Name: usuarios id_usuario; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.usuarios ALTER COLUMN id_usuario SET DEFAULT nextval('public.usuarios_id_usuario_seq'::regclass);


--
-- Name: vendedores id_vendedor; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vendedores ALTER COLUMN id_vendedor SET DEFAULT nextval('public.vendedores_id_vendedor_seq'::regclass);


--
-- Name: ventas id_venta; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.ventas ALTER COLUMN id_venta SET DEFAULT nextval('public.ventas_id_venta_seq'::regclass);


--
-- Name: cajas cajas_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cajas
    ADD CONSTRAINT cajas_pkey PRIMARY KEY (id_caja);


--
-- Name: clientes clientes_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.clientes
    ADD CONSTRAINT clientes_pkey PRIMARY KEY (id_cliente);


--
-- Name: comisiones comisiones_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.comisiones
    ADD CONSTRAINT comisiones_pkey PRIMARY KEY (id_comision);


--
-- Name: compras compras_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.compras
    ADD CONSTRAINT compras_pkey PRIMARY KEY (id_compra);


--
-- Name: config_precios config_precios_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.config_precios
    ADD CONSTRAINT config_precios_pkey PRIMARY KEY (id_config);


--
-- Name: cuentas_banco cuentas_banco_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cuentas_banco
    ADD CONSTRAINT cuentas_banco_pkey PRIMARY KEY (id_cuenta);


--
-- Name: detalle_compras detalle_compras_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_compras
    ADD CONSTRAINT detalle_compras_pkey PRIMARY KEY (id_detalle);


--
-- Name: detalle_devoluciones detalle_devoluciones_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_devoluciones
    ADD CONSTRAINT detalle_devoluciones_pkey PRIMARY KEY (id_detalle);


--
-- Name: detalle_presupuestos detalle_presupuestos_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_presupuestos
    ADD CONSTRAINT detalle_presupuestos_pkey PRIMARY KEY (id_detalle);


--
-- Name: detalle_ventas detalle_ventas_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_ventas
    ADD CONSTRAINT detalle_ventas_pkey PRIMARY KEY (id_detalle);


--
-- Name: devoluciones devoluciones_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.devoluciones
    ADD CONSTRAINT devoluciones_pkey PRIMARY KEY (id_devolucion);


--
-- Name: gastos gastos_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.gastos
    ADD CONSTRAINT gastos_pkey PRIMARY KEY (id_gasto);


--
-- Name: monedas monedas_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.monedas
    ADD CONSTRAINT monedas_pkey PRIMARY KEY (id_moneda);


--
-- Name: movimientos_banco movimientos_banco_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.movimientos_banco
    ADD CONSTRAINT movimientos_banco_pkey PRIMARY KEY (id_movimiento);


--
-- Name: movimientos_caja movimientos_caja_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.movimientos_caja
    ADD CONSTRAINT movimientos_caja_pkey PRIMARY KEY (id_movimiento);


--
-- Name: pagos_compra pagos_compra_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pagos_compra
    ADD CONSTRAINT pagos_compra_pkey PRIMARY KEY (id_pago);


--
-- Name: pagos_credito pagos_credito_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pagos_credito
    ADD CONSTRAINT pagos_credito_pkey PRIMARY KEY (id_pago);


--
-- Name: precio_por_rol precio_por_rol_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.precio_por_rol
    ADD CONSTRAINT precio_por_rol_pkey PRIMARY KEY (id_precio);


--
-- Name: presupuestos presupuestos_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.presupuestos
    ADD CONSTRAINT presupuestos_pkey PRIMARY KEY (id_presupuesto);


--
-- Name: productos productos_codigo_barra_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.productos
    ADD CONSTRAINT productos_codigo_barra_key UNIQUE (codigo_barra);


--
-- Name: productos productos_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.productos
    ADD CONSTRAINT productos_pkey PRIMARY KEY (id_producto);


--
-- Name: proveedores proveedores_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proveedores
    ADD CONSTRAINT proveedores_pkey PRIMARY KEY (id_proveedor);


--
-- Name: rol_cliente rol_cliente_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.rol_cliente
    ADD CONSTRAINT rol_cliente_pkey PRIMARY KEY (id_rol);


--
-- Name: precio_por_rol unique_producto_rol; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.precio_por_rol
    ADD CONSTRAINT unique_producto_rol UNIQUE (id_producto, id_rol);


--
-- Name: usuarios usuarios_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_pkey PRIMARY KEY (id_usuario);


--
-- Name: usuarios usuarios_usuario_key; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_usuario_key UNIQUE (usuario);


--
-- Name: vendedores vendedores_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.vendedores
    ADD CONSTRAINT vendedores_pkey PRIMARY KEY (id_vendedor);


--
-- Name: ventas ventas_pkey; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.ventas
    ADD CONSTRAINT ventas_pkey PRIMARY KEY (id_venta);


--
-- Name: cajas cajas_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.cajas
    ADD CONSTRAINT cajas_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: comisiones comisiones_id_vendedor_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.comisiones
    ADD CONSTRAINT comisiones_id_vendedor_fkey FOREIGN KEY (id_vendedor) REFERENCES public.vendedores(id_vendedor);


--
-- Name: comisiones comisiones_id_venta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.comisiones
    ADD CONSTRAINT comisiones_id_venta_fkey FOREIGN KEY (id_venta) REFERENCES public.ventas(id_venta);


--
-- Name: compras compras_id_proveedor_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.compras
    ADD CONSTRAINT compras_id_proveedor_fkey FOREIGN KEY (id_proveedor) REFERENCES public.proveedores(id_proveedor);


--
-- Name: compras compras_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.compras
    ADD CONSTRAINT compras_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: detalle_compras detalle_compras_id_compra_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_compras
    ADD CONSTRAINT detalle_compras_id_compra_fkey FOREIGN KEY (id_compra) REFERENCES public.compras(id_compra);


--
-- Name: detalle_compras detalle_compras_id_producto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_compras
    ADD CONSTRAINT detalle_compras_id_producto_fkey FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: detalle_devoluciones detalle_devoluciones_id_devolucion_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_devoluciones
    ADD CONSTRAINT detalle_devoluciones_id_devolucion_fkey FOREIGN KEY (id_devolucion) REFERENCES public.devoluciones(id_devolucion);


--
-- Name: detalle_devoluciones detalle_devoluciones_id_producto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_devoluciones
    ADD CONSTRAINT detalle_devoluciones_id_producto_fkey FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: detalle_presupuestos detalle_presupuestos_id_presupuesto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_presupuestos
    ADD CONSTRAINT detalle_presupuestos_id_presupuesto_fkey FOREIGN KEY (id_presupuesto) REFERENCES public.presupuestos(id_presupuesto);


--
-- Name: detalle_presupuestos detalle_presupuestos_id_producto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_presupuestos
    ADD CONSTRAINT detalle_presupuestos_id_producto_fkey FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: detalle_ventas detalle_ventas_ibfk_1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_ventas
    ADD CONSTRAINT detalle_ventas_ibfk_1 FOREIGN KEY (id_venta) REFERENCES public.ventas(id_venta);


--
-- Name: detalle_ventas detalle_ventas_ibfk_2; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.detalle_ventas
    ADD CONSTRAINT detalle_ventas_ibfk_2 FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: devoluciones devoluciones_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.devoluciones
    ADD CONSTRAINT devoluciones_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: devoluciones devoluciones_id_venta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.devoluciones
    ADD CONSTRAINT devoluciones_id_venta_fkey FOREIGN KEY (id_venta) REFERENCES public.ventas(id_venta);


--
-- Name: clientes fk_cliente_rol; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.clientes
    ADD CONSTRAINT fk_cliente_rol FOREIGN KEY (id_rol) REFERENCES public.rol_cliente(id_rol);


--
-- Name: precio_por_rol fk_precio_producto; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.precio_por_rol
    ADD CONSTRAINT fk_precio_producto FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: precio_por_rol fk_precio_rol; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.precio_por_rol
    ADD CONSTRAINT fk_precio_rol FOREIGN KEY (id_rol) REFERENCES public.rol_cliente(id_rol);


--
-- Name: gastos gastos_id_caja_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.gastos
    ADD CONSTRAINT gastos_id_caja_fkey FOREIGN KEY (id_caja) REFERENCES public.cajas(id_caja);


--
-- Name: gastos gastos_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.gastos
    ADD CONSTRAINT gastos_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: movimientos_banco movimientos_banco_id_cuenta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.movimientos_banco
    ADD CONSTRAINT movimientos_banco_id_cuenta_fkey FOREIGN KEY (id_cuenta) REFERENCES public.cuentas_banco(id_cuenta);


--
-- Name: movimientos_banco movimientos_banco_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.movimientos_banco
    ADD CONSTRAINT movimientos_banco_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: movimientos_caja movimientos_caja_id_caja_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.movimientos_caja
    ADD CONSTRAINT movimientos_caja_id_caja_fkey FOREIGN KEY (id_caja) REFERENCES public.cajas(id_caja);


--
-- Name: movimientos_caja movimientos_caja_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.movimientos_caja
    ADD CONSTRAINT movimientos_caja_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: pagos_compra pagos_compra_id_compra_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pagos_compra
    ADD CONSTRAINT pagos_compra_id_compra_fkey FOREIGN KEY (id_compra) REFERENCES public.compras(id_compra);


--
-- Name: pagos_compra pagos_compra_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pagos_compra
    ADD CONSTRAINT pagos_compra_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: pagos_credito pagos_credito_id_venta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.pagos_credito
    ADD CONSTRAINT pagos_credito_id_venta_fkey FOREIGN KEY (id_venta) REFERENCES public.ventas(id_venta);


--
-- Name: presupuestos presupuestos_id_cliente_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.presupuestos
    ADD CONSTRAINT presupuestos_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES public.clientes(id_cliente);


--
-- Name: presupuestos presupuestos_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.presupuestos
    ADD CONSTRAINT presupuestos_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: presupuestos presupuestos_id_vendedor_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.presupuestos
    ADD CONSTRAINT presupuestos_id_vendedor_fkey FOREIGN KEY (id_vendedor) REFERENCES public.vendedores(id_vendedor);


--
-- Name: proveedores proveedores_sesion_actualizacion_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proveedores
    ADD CONSTRAINT proveedores_sesion_actualizacion_fkey FOREIGN KEY (sesion_actualizacion) REFERENCES public.usuarios(id_usuario);


--
-- Name: proveedores proveedores_sesion_creacion_fkey; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.proveedores
    ADD CONSTRAINT proveedores_sesion_creacion_fkey FOREIGN KEY (sesion_creacion) REFERENCES public.usuarios(id_usuario);


--
-- Name: ventas ventas_ibfk_1; Type: FK CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.ventas
    ADD CONSTRAINT ventas_ibfk_1 FOREIGN KEY (id_cliente) REFERENCES public.clientes(id_cliente);


--
-- Name: SCHEMA public; Type: ACL; Schema: -; Owner: pg_database_owner
--

GRANT USAGE ON SCHEMA public TO ramonapp;


--
-- Name: TABLE cajas; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.cajas TO ramonapp;


--
-- Name: SEQUENCE cajas_id_caja_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.cajas_id_caja_seq TO ramonapp;


--
-- Name: TABLE clientes; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.clientes TO ramonapp;


--
-- Name: SEQUENCE clientes_id_cliente_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.clientes_id_cliente_seq TO ramonapp;


--
-- Name: TABLE comisiones; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.comisiones TO ramonapp;


--
-- Name: SEQUENCE comisiones_id_comision_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.comisiones_id_comision_seq TO ramonapp;


--
-- Name: TABLE compras; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.compras TO ramonapp;


--
-- Name: SEQUENCE compras_id_compra_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.compras_id_compra_seq TO ramonapp;


--
-- Name: TABLE config_precios; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.config_precios TO ramonapp;


--
-- Name: SEQUENCE config_precios_id_config_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.config_precios_id_config_seq TO ramonapp;


--
-- Name: TABLE cuentas_banco; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.cuentas_banco TO ramonapp;


--
-- Name: SEQUENCE cuentas_banco_id_cuenta_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.cuentas_banco_id_cuenta_seq TO ramonapp;


--
-- Name: TABLE detalle_compras; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.detalle_compras TO ramonapp;


--
-- Name: SEQUENCE detalle_compras_id_detalle_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.detalle_compras_id_detalle_seq TO ramonapp;


--
-- Name: TABLE detalle_devoluciones; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.detalle_devoluciones TO ramonapp;


--
-- Name: SEQUENCE detalle_devoluciones_id_detalle_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.detalle_devoluciones_id_detalle_seq TO ramonapp;


--
-- Name: TABLE detalle_presupuestos; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.detalle_presupuestos TO ramonapp;


--
-- Name: SEQUENCE detalle_presupuestos_id_detalle_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.detalle_presupuestos_id_detalle_seq TO ramonapp;


--
-- Name: TABLE detalle_ventas; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.detalle_ventas TO ramonapp;


--
-- Name: SEQUENCE detalle_ventas_id_detalle_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.detalle_ventas_id_detalle_seq TO ramonapp;


--
-- Name: TABLE devoluciones; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.devoluciones TO ramonapp;


--
-- Name: SEQUENCE devoluciones_id_devolucion_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.devoluciones_id_devolucion_seq TO ramonapp;


--
-- Name: TABLE gastos; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.gastos TO ramonapp;


--
-- Name: SEQUENCE gastos_id_gasto_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.gastos_id_gasto_seq TO ramonapp;


--
-- Name: TABLE monedas; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.monedas TO ramonapp;


--
-- Name: SEQUENCE monedas_id_moneda_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.monedas_id_moneda_seq TO ramonapp;


--
-- Name: TABLE movimientos_banco; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.movimientos_banco TO ramonapp;


--
-- Name: SEQUENCE movimientos_banco_id_movimiento_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.movimientos_banco_id_movimiento_seq TO ramonapp;


--
-- Name: TABLE movimientos_caja; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.movimientos_caja TO ramonapp;


--
-- Name: SEQUENCE movimientos_caja_id_movimiento_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.movimientos_caja_id_movimiento_seq TO ramonapp;


--
-- Name: TABLE pagos_compra; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.pagos_compra TO ramonapp;


--
-- Name: SEQUENCE pagos_compra_id_pago_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.pagos_compra_id_pago_seq TO ramonapp;


--
-- Name: TABLE pagos_credito; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.pagos_credito TO ramonapp;


--
-- Name: SEQUENCE pagos_credito_id_pago_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.pagos_credito_id_pago_seq TO ramonapp;


--
-- Name: TABLE precio_por_rol; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.precio_por_rol TO ramonapp;


--
-- Name: SEQUENCE precio_por_rol_id_precio_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.precio_por_rol_id_precio_seq TO ramonapp;


--
-- Name: TABLE presupuestos; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.presupuestos TO ramonapp;


--
-- Name: SEQUENCE presupuestos_id_presupuesto_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.presupuestos_id_presupuesto_seq TO ramonapp;


--
-- Name: TABLE productos; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.productos TO ramonapp;


--
-- Name: SEQUENCE productos_id_producto_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.productos_id_producto_seq TO ramonapp;


--
-- Name: TABLE proveedores; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.proveedores TO ramonapp;


--
-- Name: SEQUENCE proveedores_id_proveedor_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT SELECT,USAGE ON SEQUENCE public.proveedores_id_proveedor_seq TO ramonapp;


--
-- Name: TABLE rol_cliente; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.rol_cliente TO ramonapp;


--
-- Name: SEQUENCE rol_cliente_id_rol_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.rol_cliente_id_rol_seq TO ramonapp;


--
-- Name: TABLE usuarios; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.usuarios TO ramonapp;


--
-- Name: SEQUENCE usuarios_id_usuario_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.usuarios_id_usuario_seq TO ramonapp;


--
-- Name: TABLE vendedores; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.vendedores TO ramonapp;


--
-- Name: SEQUENCE vendedores_id_vendedor_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.vendedores_id_vendedor_seq TO ramonapp;


--
-- Name: TABLE ventas; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON TABLE public.ventas TO ramonapp;


--
-- Name: SEQUENCE ventas_id_venta_seq; Type: ACL; Schema: public; Owner: postgres
--

GRANT ALL ON SEQUENCE public.ventas_id_venta_seq TO ramonapp;


--
-- PostgreSQL database dump complete
--

\unrestrict IWYA2GdvXfvQAcKq8jIFplfc8YfAgSeVNtlJy9lvAh5Hy8GXeBNWC7GYCd7G8nb

INSERT INTO usuarios (id_usuario, nombre_completo, usuario, password, rol) VALUES (1, 'Alejandro Melgarejo', 'admin', '1234', 'administrador');
