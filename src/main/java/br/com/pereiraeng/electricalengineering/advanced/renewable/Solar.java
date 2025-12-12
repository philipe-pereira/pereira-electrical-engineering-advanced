package br.com.pereiraeng.electricalengineering.advanced.renewable;

import java.util.Calendar;
import java.util.GregorianCalendar;

import br.com.pereiraeng.core.TimeUtils;
import br.com.pereiraeng.math.Funcao;
import br.com.pereiraeng.math.Integrador;

public class Solar {

	/**
	 * Potência média que chega do Sol na Terra, em W/m^2
	 */
	public static final double B0 = 1367.;

	/**
	 * Valor aconselhável para o albedo
	 */
	public static final double RHO_0 = 0.2;

	/**
	 * Inclinação do eixo de rotação da Terra, em radianos
	 */
	public static final double INCL = Math.toRadians(23.45);

	/**
	 * Seno do ângulo de inclinação do eixo de rotação da Terra, em radianos
	 */
	private static final double SIN_INCL = Math.sin(INCL);

	/**
	 * número inteiro que indica o método utilizado para o cálculo da declinação:
	 * <ol start="0">
	 * <li>para o método apresentado no artigo <i>Cooper PI. The absorption of
	 * radiation in solar stills. Solar Energy. 1969 ;12:333 - 346</i>;</i>
	 * <li>para o método apresentado no livro <i>Luque A, Hegedus S. Handbook of
	 * Photovoltaic Science and Engineering. 2003 :1117</i>;</i>
	 * <li>para o método apresentado em
	 * <a href= "http://www.powerfromthesun.net/Book/chapter03/chapter03.html"
	 * >Power from the Sun</a>.</i>
	 * </ol>
	 */
	private static final int DECL_DEF = 1;

	/**
	 * número inteiro que indica o método utilizado para o cálculo da densidade de
	 * potência irradiada difusa: 0 -> céu isotrópico (subestimado), 1 -> radiação
	 * difusa vem do Sol (superestimado), 2 -> modelo anisotrópico (<i>Hay and
	 * Davies</i>)
	 */
	private static final int DIF_DEF = 2;

	/**
	 * Passo de integração (e divisão de períodos) do cálculo de energia, dado em
	 * minutos
	 */
	private static final double INT_STEP_MIN = 15.;

	private static final int YEAR = 2015;

	// ============================= HORA SOLAR =============================

	/**
	 * Função que calcula a hora angular (também chamado hora solar real), para um
	 * dado horário e para uma dada localidade. Vale 0 para o meio-dia solar (que
	 * pode não ocorrer para o meio-dia horário devido a excentricidade da Terra e
	 * devido aos ajustes artificiais de horário). É a função inversa de
	 * {@link Solar#getHour(double, Calendar, double)}.
	 * 
	 * @param c   objeto que representa a hora local
	 * @param lon longitude do local considerado, em radianos
	 * @return hora angular, em radianos
	 */
	public static double getHra(Calendar c, double lon) {
		// --------------------- Fatores de correção -----------------------

		// local standard time meridian
		// 0.261799388 = 2* Math.PI / 24 (ângulo que a terra gira, em radianos,
		// ao longo de uma hora)
		double lstm = 0.261799388 * ((c.get(Calendar.DST_OFFSET) + c.get(Calendar.ZONE_OFFSET)) / 3_600_000L);
		// Time correction factor
		// 3.819718634 = 24 / 2 / Math.PI (horas que decorrem quando a Terra
		// gira um ângulo de 1 radiano)
		double tc = 3.819718634 * (lon - lstm) + getEot(getB(c.get(Calendar.DAY_OF_YEAR))) / 60.;

		// -------------------------------------------------------------------

		// local time
		double lt = TimeUtils.getMillisecondsFromMidnight(c) / 3_600_000.;
		// local solar time
		double lst = lt + tc;
		return 0.261799388 * (lst - 12.);
	}

	/**
	 * Função que calcula a horário a partir da hora angular. É a função inversa de
	 * {@link Solar#getHra(Calendar, double)}.
	 * 
	 * @param hra hora angular, em radianos
	 * @param day objeto {@link Calendar} trazendo informações sobre o dia em que
	 *            será feita a conversão
	 * @param lon longitude do local considerado, em radianos
	 * @return objeto que representa a hora correspondente ao ângulo horário
	 */
	public static Calendar getHour(double hra, Calendar day, double lon) {
		// --------------------- Fatores de correção -----------------------

		double lstm = 0.261799388 * ((day.get(Calendar.DST_OFFSET) + day.get(Calendar.ZONE_OFFSET)) / 3_600_000L);
		double tc = 3.819718634 * (lon - lstm) + getEot(getB(day.get(Calendar.DAY_OF_YEAR))) / 60.;

		// -------------------------------------------------------------------

		// local solar time
		double lst = 3.819718634 * hra + 12;
		double lt = lst - tc;

		Calendar out = new GregorianCalendar(day.get(Calendar.YEAR), day.get(Calendar.MONTH),
				day.get(Calendar.DAY_OF_MONTH));
		out.add(Calendar.MILLISECOND, (int) (lt * 3_600_000.));
		return out;
	}

	private static double getEot(double b) {
		return 9.87 * Math.sin(2 * b) - 7.53 * Math.cos(b) - 1.5 * Math.sin(b);
	}

	/**
	 * Função que retorna a posição angular da Terra com relação ao Sol. A
	 * referência é o equinócio de Outono do hemisfério Sul (22/3).
	 * 
	 * @param dia dia do ano, contados a partir do primeiro de janeiro (considerado
	 *            o dia 1)
	 * @return posição angular da Terra em radianos
	 */
	private static double getB(int dia) {
		// 0.01721420632103996 = 2. * Math.PI / 365
		return 0.01721420632103996 * (dia - 81.);
	}

	// ============================= CALENDÁRIO =============================

	/**
	 * Função que retorna o dia do mês em que a densidade de energia incidente do
	 * espaço é igual a média diária do mês
	 * 
	 * @param month numéro do mês, e.g. Janeiro é 0 (assim como a numeração da
	 *              classe {@link Calendar}).
	 * @return dia do mês em que B0d = B0dm
	 */
	public static int getMedDay(int month) {
		switch (month) {
		case 0:
			return 17;
		case 1:
			return 14;
		case 2:
		case 3:
		case 4:
			return 15;
		case 5:
			return 10;
		case 6:
		case 7:
		case 8:
		case 10:
			return 18;
		case 9:
			return 19;
		case 11:
			return 13;
		default:
			return -1;
		}
	}

	/**
	 * Função que retorna o dia do <strong>ano</strong> (i.e., contado a partir do
	 * primeiro de janeiro) em que a densidade de energia incidente do espaço é
	 * igual a média diária do mês
	 * 
	 * @param month numéro do mês, e.g. Janeiro é 0 (assim como a numeração da
	 *              classe {@link Calendar}).
	 * @return dia do ano, contados a partir do primeiro de janeiro (considerado o
	 *         dia 1)
	 */
	public static int getMedDayYear(int month) {
		switch (month) {
		case 0:
			return 17;
		case 1:
			return 45;
		case 2:
			return 74;
		case 3:
			return 105;
		case 4:
			return 135;
		case 5:
			return 161;
		case 6:
			return 199;
		case 7:
			return 230;
		case 8:
			return 261;
		case 9:
			return 292;
		case 10:
			return 322;
		case 11:
			return 347;
		default:
			return -1;
		}
	}

	// ====================== COORDENADAS DO SOL NO CÉU =====================

	/**
	 * Função que retorna a declinação do Sol (isto é o ângulo formado entre a
	 * trajetória do Sol sobre o ponto de máxima incidência e a linha do Equador).
	 * 
	 * @param dia dia do ano, contados a partir do primeiro de janeiro (considerado
	 *            o dia 1)
	 * @return valor da declinação, em radianos.
	 */
	private static double getDeclination(int dia) {
		double out = 0;
		switch (DECL_DEF) {
		case 0:
			out = Math.asin(SIN_INCL * Math.sin(getB(dia)));
			break;
		case 1:
			out = INCL * Math.sin(getB(dia));
			break;
		case 2:
			out = Math.asin(0.39795 * Math.cos(0.01720248870643171060903297332145 * (dia - 173)));
			break;
		default:
			break;
		}
		return out;
	}

	/**
	 * Função que retorna o ângulo formado entre o Sol e o plano horizontal
	 * 
	 * @param decl declinação do Sol, em radianos
	 * @param lat  latitude do local, em radianos
	 * @param hra  hora angular (também chamado hora solar real), em radianos. Vale
	 *             0 para o meio-dia solar (que pode não ocorrer para o meio-dia
	 *             horário devido a excentricidade da Terra e devido aos ajustes
	 *             artificiais de horário).
	 * @return elevação, em radianos
	 */
	public static double getElevation(double decl, double lat, double hra) {
		return Math.asin(getCosZenith(decl, lat, hra));
	}

	/**
	 * Função que retorna o ângulo formado entre o Sol e o zenite
	 * 
	 * @param decl declinação do Sol, em radianos
	 * @param lat  latitude do local, em radianos
	 * @param hra  hora angular (também chamado hora solar real), em radianos. Vale
	 *             0 para o meio-dia solar (que pode não ocorrer para o meio-dia
	 *             horário devido a excentricidade da Terra e devido aos ajustes
	 *             artificiais de horário).
	 * @return zenite, em radianos
	 */
	public static double getZenith(double decl, double lat, double hra) {
		return Math.acos(getCosZenith(decl, lat, hra));
	}

	private static double getCosZenith(double decl, double lat, double hra) {
		return Math.sin(decl) * Math.sin(lat) + Math.cos(decl) * Math.cos(lat) * Math.cos(hra);
	}

	/**
	 * Função que retorna o ângulo formado entre o plano do Sol e a direção Sul da
	 * Terra
	 * 
	 * @param decl      declinação do Sol, em radianos
	 * @param lat       latitude do local, em radianos
	 * @param elevation elevação, em radianos
	 * @return azimute, em radianos
	 */
	public static double getAzimuth(double decl, double lat, double elevation) {
		return Math.acos((Math.sin(elevation) * Math.sin(lat) - Math.sin(decl)) / (Math.cos(elevation) * Math.cos(lat))
				* Math.signum(lat));
	}

	/**
	 * Função que retorna a hora angular do dia em que nasce (e se põe) o Sol. O
	 * resultado é a solução da equação na qual a elevação é nula para um dado valor
	 * de latitude e declinação.
	 * 
	 * @param decl declinação do Sol, em radianos
	 * @param lat  latitude do local, em radianos
	 * @return hora angular do nascer do Sol, em radianos
	 */
	public static double getSunrise(double decl, double lat) {
		return -Math.acos(-Math.tan(decl) * Math.tan(lat));
	}

	// ======== RADIAÇÃO QUE CHEGA DO ESPAÇO E ATRAVESSA A ATMOSFERA ========

	/**
	 * Função que retorna a excentricidade da órbita da Terra ao redor do Sol
	 * 
	 * @param dia dia do ano, contados a partir do primeiro de janeiro (considerado
	 *            o dia 1).
	 * @return fator de correção da potência que chega do Sol devido às variações da
	 *         distância
	 */
	public static double getEccentricity(int dia) {
		// 0.01721420632103996 = 2. * Math.PI / 365
		return 1 + 0.033 * Math.cos(0.01721420632103996 * dia);
	}

	/**
	 * Função que calcula o air mass em função da latitude e da posição do Sol
	 * 
	 * @param decl declinação do Sol, em radianos
	 * @param lat  latitude do local, em radianos
	 * @param hra  hora angular (também chamado hora solar real), em radianos. Vale
	 *             0 para o meio-dia solar (que pode não ocorrer para o meio-dia
	 *             horário devido a excentricidade da Terra e devido aos ajustes
	 *             artificiais de horário).
	 * @return retorna a massa de ar
	 */
	public static double getAM(double decl, double lat, double hra) {
		return 1 / getCosZenith(decl, lat, hra);
	}

	/**
	 * Função que retorna uma aproximação empírica da radiação <strong>instantânea
	 * global</strong> que atinge um dado ponto da superfície da Terra em função do
	 * horário e das coordenadas do ponto <strong>considerando que não há nuvens no
	 * céu</strong>.
	 * 
	 * @param e0   coeficiente de excentricidade da órbita da Terra ao redor do Sol
	 *             (ver {@link Solar#getEccentricity(int)}).
	 * @param decl declinação do Sol, em radianos
	 * @param lat  latitude do local, em radianos
	 * @param hra  hora angular (também chamado hora solar real), em radianos. Vale
	 *             0 para o meio-dia solar (que pode não ocorrer para o meio-dia
	 *             horário devido a excentricidade da Terra e devido aos ajustes
	 *             artificiais de horário).
	 * @return fluxo potência global que atravessa o plano perpendicular aos raios
	 *         incidentes, em W/m^2
	 */
	public static double getG0_cl(double e0, double decl, double lat, double hra) {
		double cosZenith = getCosZenith(decl, lat, hra);
		// G = B0 * e0 * 0,74^(AM^0,678), onde AM = 1/cos(tzs)
		// G0 = G * cos(tzs)
		if (cosZenith >= 0.)
			return cosZenith * B0 * e0 * Math.pow(0.74, Math.pow(1 / cosZenith, 0.678));
		else
			return 0.;
	}

	/**
	 * Função que retorna uma aproximação empírica da energia
	 * <strong>global</strong> incidente que atinge um dado ponto da superfície da
	 * Terra em função do horário e das coordenadas do ponto <strong>considerando
	 * que não há nuvens no céu</strong>. Esse valor é obtido a partir da
	 * {@link Integrador#integraT(Funcao, double[], double[], double[]) integração
	 * numérica} da função que calcula o valor da
	 * {@link Solar#getG0_cl(double, double, double, double) radiação global
	 * instantânea}.
	 * 
	 * @param dia dia do ano, contados a partir do primeiro de janeiro (considerado
	 *            o dia 1)
	 * @param lat latitude do local, em radianos
	 * @param lon longitude do local considerado, em radianos
	 * @return vetor com 24 posições indicando o valor da energia global que
	 *         atravessa o plano perpendicular aos raios incidentes, em Wh/m^2
	 */
	public static double[] getG0h_cl(int dia, double lat, double lon) {
		double e0 = getEccentricity(dia), decl = getDeclination(dia);
		Calendar c = new GregorianCalendar(YEAR, 0, dia);

		Funcao f = new Funcao() {
			@Override
			public double[] ft(double[] xt, double t, double[] vars) {
				double e0 = vars[0];
				double decl = vars[1];
				double lat = vars[2];
				double lon = vars[3];

				Calendar c = Calendar.getInstance();
				c.setTimeInMillis((long) t);

				return new double[] { getG0_cl(e0, decl, lat, getHra(c, lon)) };
			}
		};

		double[] out = new double[24];
		for (int i = 0; i < 24; i++) {
			// intervalo inferior
			Calendar inf = c;
			// intervalo superior
			Calendar sup = (Calendar) c.clone();
			sup.add(Calendar.HOUR_OF_DAY, 1);

			double gh = Integrador.integraT(f, null, new double[] { inf.getTimeInMillis(), sup.getTimeInMillis() }, e0,
					decl, lat, lon);
			// a integração foi feita em milissegundos, ou seja, o resultado
			// está em Wms... resultado deve ser dividido por 3.600.000 para se
			// obter o valor em Wh
			out[i] = gh / 3600_000;

			// intervalo inferior vira o superior para o próximo intervalo a ser
			// integrado
			c = sup;
		}

		return out;
	}

	// ================= DECOMPOSIÇÃO DA POTÊNCIA INCIDENTE =================

	/**
	 * Função que retorna a densidade de energia que veio do espaço e que incidiu
	 * através de um plano perpendicular à superfície da Terra cuja latitude é dada
	 * ao longo de um dado dia.
	 * 
	 * @param dia dia do ano, contados a partir do primeiro de janeiro (considerado
	 *            o dia 1)
	 * @param lat latitude do local, em radianos
	 * @return energia que veio do espaço e incidiu num dado ponto ao longo do dado
	 *         dia, em Wh/m^2
	 */
	public static double getB0d0(int dia, double lat) {
		double decl = getDeclination(dia);
		return getB0d0(getEccentricity(dia), getSunrise(decl, lat), decl, lat);
	}

	/**
	 * Função que retorna a densidade de energia que veio do espaço e que incidiu
	 * através de um plano perpendicular à superfície da Terra cuja latitude é dada
	 * ao longo de um dado dia.
	 * 
	 * @param e0   coeficiente de excentricidade da órbita da Terra ao redor do Sol
	 *             (ver {@link Solar#getEccentricity(int)}).
	 * @param ws   hora angular do nascer do Sol para um dado dia, em radianos
	 * @param decl declinação do Sol, em radianos
	 * @param lat  latitude do local, em radianos
	 * @return energia que veio do espaço e incidiu num dado ponto ao longo do dado
	 *         dia, em Wh/m^2
	 */
	public static double getB0d0(double e0, double ws, double decl, double lat) {
		return (24 * B0 * e0 / Math.PI)
				* (-ws * Math.sin(decl) * Math.sin(lat) - Math.cos(decl) * Math.cos(lat) * Math.sin(ws));
	}

	/**
	 * Função que retorna a densidade de energia <strong>média diária ao longo de um
	 * período de dias</strong> que veio do espaço e que incidiu através de um plano
	 * perpendicular à superfície da Terra cuja latitude é dada.
	 * 
	 * @param begin início do período de dias
	 * @param end   fim do período de dias
	 * @param lat   latitude do local, em radianos
	 * @return energia média diária que veio do espaço e incidiu num dado ponto ao
	 *         longo do dado dia, em Wh/m^2
	 */
	public static double getB0dp0(int begin, int end, double lat) {
		double out = 0;

		for (int d = begin; d < end; d++) {
			double decl = getDeclination(d);
			out += getB0d0(getEccentricity(d), getSunrise(decl, lat), decl, lat);
		}
		return out / (end - begin);
	}

	/**
	 * Função que retorna a densidade de energia <strong>média diária ao longo de um
	 * dado mês</strong> que veio do espaço e que incidiu através de um plano
	 * perpendicular à superfície da Terra cuja latitude é dada.
	 * 
	 * @param month numéro do mês, e.g. Janeiro é 0 (assim como a numeração da
	 *              classe {@link Calendar}).
	 * @param lat   latitude do local, em radianos
	 * @return energia média diária que veio do espaço e incidiu num dado ponto, em
	 *         Wh/m^2
	 */
	public static double getB0dm0(int month, double lat) {
		return getB0d0((new GregorianCalendar(YEAR, month, getMedDay(month))).get(Calendar.DAY_OF_YEAR), lat);
	}

	/**
	 * Função que calcula o índice de clareza de uma dada região a partir da
	 * densidade de energia global diária média num ponto
	 * 
	 * @param gdm0  densidade de energia global média diária ao longo de um dado mês
	 *              que incidiu através de um plano perpendicular a uma superfície a
	 *              uma dada latitude, em Wh/m^2.
	 * @param month numéro do mês, e.g. Janeiro é 0 (assim como a numeração da
	 *              classe {@link Calendar}).
	 * @param lat   latitude do local, em radianos
	 * @return relação entre a energia global e a energia vinda do espaço
	 */
	public static double getKTm(double gdm0, int month, double lat) {
		return gdm0 / getB0dm0(month, lat);
	}

	/**
	 * Função que calcula a fração difusa da radiação horizontal de uma dada região
	 * a partir da densidade de energia global diária média num ponto
	 * 
	 * @param gdm0  densidade de energia <strong>global média diária ao longo de um
	 *              dado mês</strong> que incidiu através de um plano perpendicular
	 *              a uma superfície a uma dada latitude, em Wh/m^2.
	 * @param month numéro do mês, e.g. Janeiro é 0 (assim como a numeração da
	 *              classe {@link Calendar}).
	 * @param lat   latitude do local, em radianos
	 * @return relação entre a energia difusa e a energia global (o valor é obtido a
	 *         partir da expressão empírica: FDm = 1 - 1.13*KTm)
	 */
	public static double getFDm(double gdm0, int month, double lat) {
		return 1 - 1.13 * getKTm(gdm0, month, lat);
	}

	/**
	 * Função que calcula a densidade média de energia difusa diária, calculada ao
	 * longo de um mês, que incide através de um plano perpendicular à superfície da
	 * Terra cuja latitude é dada.
	 * 
	 * @param gdm0  densidade de energia <strong>global média diária ao longo de um
	 *              dado mês</strong> que incidiu através de um plano perpendicular
	 *              a uma superfície a uma dada latitude, em Wh/m^2.
	 * @param month numéro do mês, e.g. Janeiro é 0 (assim como a numeração da
	 *              classe {@link Calendar}).
	 * @param lat   latitude do local, em radianos
	 * @return densidade de energia <strong>difusa média diária ao longo de um dado
	 *         mês</strong> que incidiu através de um plano perpendicular a uma
	 *         superfície a uma dada latitude, em Wh/m^2.
	 */
	public static double getDdm0(double gdm0, int month, double lat) {
		return gdm0 * getFDm(gdm0, month, lat);
	}

	/**
	 * Função que retorna a relação entre o fluxo difuso instantâneo D(0) e a
	 * densidade de energia difusa diária Dd(0). Essa relação é obtida a partir da
	 * constatação empírica de que seu valor é igual à relação entre o fluxo vindo
	 * do espaço B0(0) e a densidade de energia vinda do espaço diária B0d(0).
	 * 
	 * @param hra hora angular, em radianos
	 * @param ws  hora angular do nascer do Sol, em radianos
	 * @return relação D(0)/Dd(0)
	 */
	public static double getRD(double hra, double ws) {
		if (hra < ws || hra > -ws)
			return 0;
		return (Math.PI / 24) * (Math.cos(hra) - Math.cos(ws)) / (ws * Math.cos(ws) - Math.sin(ws));
	}

	/**
	 * Função que retorna a relação entre o fluxo global instantâneo G(0) e a
	 * densidade de energia global diária Gd(0). Essa relação é obtida a partir de
	 * relações empíricas estabelecidas a partir de rD.
	 * 
	 * @param rD  relação D(0)/Dd(0)
	 * @param hra hora angular, em radianos
	 * @param ws  hora angular do nascer do Sol, em radianos
	 * @return relação G(0)/Gd(0)
	 */
	public static double getRG(double rD, double hra, double ws) {
		return rD * (getA(ws) + getB(ws) * Math.cos(hra));
	}

	private static double getA(double ws) {
		return 0.4090 - 0.5016 * Math.sin(ws + Math.PI / 3);
	}

	private static double getB(double ws) {
		return 0.6609 + 0.4767 * Math.sin(ws + Math.PI / 3);
	}

	/**
	 * Função que obtem as parcelas da densidade de potência (direta, difusa,
	 * refletida e global) do dia médio do mês (ver {@link Solar#getMedDay(int)} )
	 * para um determinado horário a partir do valor da densidade de energia global
	 * média diária ao longo do mês considerado em um dado local.
	 * 
	 * @param gdm0  densidade de energia <strong>global média diária ao longo de um
	 *              dado mês</strong> que incidiu através de um plano perpendicular
	 *              a uma superfície a uma dada latitude, em Wh/m^2.
	 * @param month numéro do mês, e.g. Janeiro é 0 (assim como a numeração da
	 *              classe {@link Calendar}).
	 * @param hra   hora angular (também chamado hora solar real), em radianos. Vale
	 *              0 para o meio-dia solar (que pode não ocorrer para o meio-dia
	 *              horário devido a excentricidade da Terra e devido aos ajustes
	 *              artificiais de horário).
	 * @param lat   latitude do local, em radianos
	 * @return vetor contendo as densidades de potência direta B(0), difusa D(0),
	 *         refletida (albedo) R(0)=0 e global G(0)
	 */
	public static double[] getBDRGhm0(double gdm0, int month, double hra, double lat) {
		double ws = getSunrise(getDeclination(getMedDayYear(month)), lat);
		double rd = getRD(hra, ws);

		double[] bdrg0 = new double[4];
		bdrg0[3] = gdm0 * getRG(rd, hra, ws);
		bdrg0[1] = getDdm0(gdm0, month, lat) * rd;
		bdrg0[0] = bdrg0[3] - bdrg0[1];
		return bdrg0;
	}

	// ====================== INCIDÊNCIA SOBRE UM PLANO =====================

	/**
	 * Função que calcula o cosseno do ângulo formado pelo vetor perpendicular a um
	 * dado plano e a direção dos raios do Sol
	 * 
	 * @param decl  declinação do Sol, em radianos
	 * @param lat   latitude do local, em radianos
	 * @param hra   hora angular (também chamado hora solar real), em radianos. Vale
	 *              0 para o meio-dia solar (que pode não ocorrer para o meio-dia
	 *              horário devido a excentricidade da Terra e devido aos ajustes
	 *              artificiais de horário).
	 * @param alpha ângulo de azimute, medido a partir da direção que aponta para a
	 *              linha Equador
	 * @param beta  inclinação com relação ao plano horizontal, em radianos
	 * @return cosseno do ângulo de incidência sobre o plano
	 */
	public static double getCosSolarIncidence(double decl, double lat, double hra, double alpha, double beta) {
		return Math.sin(decl) * Math.sin(lat) * Math.cos(beta)
				- Math.signum(lat) * Math.sin(decl) * Math.cos(lat) * Math.sin(beta) * Math.cos(alpha)
				+ Math.cos(decl) * Math.cos(lat) * Math.cos(beta) * Math.cos(hra)
				+ Math.signum(lat) * Math.cos(decl) * Math.sin(lat) * Math.sin(beta) * Math.cos(alpha) * Math.cos(hra)
				+ Math.cos(decl) * Math.sin(alpha) * Math.sin(hra) * Math.sin(beta);
	}

	/**
	 * Função que recalcula os valores das parcelas de densidade de potência obtidos
	 * em um plano horizontal para aqueles que seriam obtidos em um plano cuja
	 * orientação foi dada.
	 * 
	 * @param bdrg         vetor contendo as densidades de potência direta B(0),
	 *                     difusa D(0), refletida (albedo) R(0) e global G(0)
	 * @param dayOfTheYear dia do ano, contados a partir do primeiro de janeiro
	 *                     (considerado o dia 1)
	 * @param hra          hora angular (também chamado hora solar real), em
	 *                     radianos. Vale 0 para o meio-dia solar (que pode não
	 *                     ocorrer para o meio-dia horário devido a excentricidade
	 *                     da Terra e devido aos ajustes artificiais de horário).
	 * @param lat          latitude do local, em radianos
	 * @param alpha        ângulo de azimute, medido a partir da direção que aponta
	 *                     para a linha Equador, em radianos
	 * @param beta         ângulo do plano considerado, medido a partir do
	 *                     horizontal, em radianos
	 * @param rho          albedo
	 * @return vetor contendo as densidades de potência direta B(beta,alpha), difusa
	 *         D(beta,alpha), refletida (albedo) R(beta,alpha) e global
	 *         G(beta,alpha) para a direção indicada
	 */
	public static double[] changeOrientation(double[] bdrg, int dayOfTheYear, double hra, double lat, double alpha,
			double beta, double rho) {
		double decl = getDeclination(dayOfTheYear);

		double cosZs = getCosZenith(decl, lat, hra);
		double cosThS = getCosSolarIncidence(decl, lat, hra, alpha, beta);
		double f = Math.max(0, cosThS) / cosZs;

		double dif = 0.;

		switch (DIF_DEF) {
		case 0:
			// céu isotrópico (subestimado)
			dif = bdrg[1] * (1 + Math.cos(beta)) / 2;
			break;
		case 1:
			// radiação difusa vem do Sol (superestimado)
			dif = bdrg[1] * f;
			break;
		case 2:
			// modelo anisotrópico (Hay and Davies)
			double k1 = cosZs >= 0 ? bdrg[0] / (B0 * getEccentricity(dayOfTheYear) * cosZs) : 1;
			double di = bdrg[1] * (1 - k1) * (1 + Math.cos(beta)) / 2;
			double dc = bdrg[1] * k1 * f;
			dif = di + dc;
			break;
		default:
			break;
		}

		double[] out = new double[4];
		out[0] = bdrg[0] * f;
		out[1] = dif;
		out[2] = bdrg[3] * rho * (1 - Math.cos(beta)) / 2;
		out[3] = out[0] + out[1] + out[2];
		return out;
	}

	// ====================== CÁLCULO DE VALORES MÉDIOS =====================

	/**
	 * Função que calcula os valores densidade de energia <strong>global média
	 * diária ao longo de um dado mês</strong> para um plano cuja orientação foi
	 * dada.
	 * 
	 * @param gdm0  densidade de energia <strong>global média diária ao longo de um
	 *              dado mês</strong> que incidiu através de um plano horizontal
	 *              numa dada latitude, em Wh/m^2.
	 * @param month numéro do mês, e.g. Janeiro é 0 (assim como a numeração da
	 *              classe {@link Calendar}).
	 * @param lat   latitude do local, em radianos
	 * @param alpha ângulo de azimute, medido a partir da direção que aponta para a
	 *              linha Equador
	 * @param beta  ângulo do plano considerado, medido a partir do horizontal, em
	 *              radianos
	 * @param rho   albedo
	 * @return densidade de energia <strong>global média diária ao longo de um dado
	 *         mês</strong> que incidiu através de um plano cuja inclinação é dada
	 *         pelos ângulos alpha e beta, em Wh/m^2.
	 */
	public static double gdm0toGdmBA(double gdm0, int month, double lat, double alpha, double beta, double rho) {
		double gBA = 0.;

		// passo de hora angular = tempo em minutos / graus que a Terra gira
		// em um minuto
		double degStep = INT_STEP_MIN / 4.;
		// ao longo de todo o dia
		for (double deg = -180.; deg <= 180.; deg += degStep) {
			double hra = Math.toRadians(deg);
			double[] bdrgBA = changeOrientation(getBDRGhm0(gdm0, month, hra, lat), getMedDayYear(month), hra, lat,
					alpha, beta, rho);
			gBA += bdrgBA[3];
		}

		return gBA * INT_STEP_MIN / 60.;
	}

	/**
	 * Função que calcula as médias horárias ao longo dos meses da densidade de
	 * energia
	 * 
	 * @param gdm0  vetor de densidades de energia <strong>global média diária ao
	 *              longo de diferentes meses</strong> que incidiu através de um
	 *              plano horizontal numa dada latitude, em Wh/m^2.
	 * @param lat   latitude do local, em radianos
	 * @param lon   longitude do local, em radianos
	 * @param alpha ângulo de azimute, medido a partir da direção que aponta para a
	 *              linha Equador, em radianos
	 * @param beta  ângulo do plano considerado, medido a partir do horizontal, em
	 *              radianos
	 * @param rho   albedo
	 * @return matriz com os valores da densidade de energia onde o primeiro índice
	 *         é o dos meses e o segundo das horas, em Wh/m^2
	 */
	public static double[][] getGhmBA(double[] gdm0, double lat, double lon, double alpha, double beta, double rho) {
		double[][] ghmBA = new double[12][24];

		for (int m = 0; m < 12; m++) {
			int day = getMedDay(m);

			for (int h = 0; h < 23; h++) {
				double hra = getHra(new GregorianCalendar(YEAR, m, day, h, 30), lon);

				double[] bdrgBA = changeOrientation(getBDRGhm0(gdm0[m], m, hra, lat), getMedDayYear(m), hra, lat, alpha,
						beta, rho);
				ghmBA[m][h] = bdrgBA[3];
			}
		}
		return ghmBA;
	}

	/**
	 * Função que calcula os valores densidade de energia <strong>global média
	 * diária ao longo do ano</strong> para um plano cuja orientação foi dada.
	 * 
	 * @param gdm0  vetor de densidades de energia <strong>global média diária ao
	 *              longo de diferentes meses</strong> que incidiu através de um
	 *              plano horizontal numa dada latitude, em Wh/m^2.
	 * @param lat   latitude do local, em radianos
	 * @param alpha ângulo de azimute, medido a partir da direção que aponta para a
	 *              linha Equador
	 * @param beta  ângulo do plano considerado, medido a partir do horizontal, em
	 *              radianos
	 * @param rho   albedo
	 * @return densidade de energia <strong>global média diária ao longo do
	 *         ano</strong> que incidiu através de um plano cuja inclinação é dada
	 *         pelos ângulos alpha e beta, em Wh/m^2.
	 */
	public static double gdm0toGdyBA(double[] gdm0, double lat, double alpha, double beta, double rho) {
		double gdyBA = 0;

		for (int m = 0; m < 12; m++) {
			double gdmBA = gdm0toGdmBA(gdm0[m], m, lat, alpha, beta, rho);
			gdyBA += (gdmBA * TimeUtils.daysInMonth(YEAR, m));
		}
		gdyBA /= 365;

		return gdyBA;
	}

	// ============================= OTIMIZAÇÃO =============================

	/**
	 * Função que calcula o valor estimado da inclinação que maximiza a captução de
	 * energia pelos painéis em função da latitude. Esse valor é obtido a partir de
	 * uma relação experimental indicada no livro <i>Luque A, Hegedus S. Handbook of
	 * Photovoltaic Science and Engineering. 2003</i>.
	 * 
	 * @param lat latitude, em radianos
	 * @return inclinação ótima estimada, em radianos
	 */
	public static double getBetaOpt(double lat) {
		return Math.abs(lat) * 0.69 + 0.0645771823237902;
	}

	/**
	 * Função que procura o ângulo de inclinação que otimiza a energia média diária
	 * ao longo do ano
	 * 
	 * @param gdm0 vetor de densidades de energia <strong>global média diária ao
	 *             longo de diferentes meses</strong> que incidiu através de um
	 *             plano horizontal numa dada latitude, em Wh/m^2.
	 * @param lat  latitude do local, em radianos
	 * @param rho  albedo
	 * @return ângulo de inclinação que maximiza a captação de energia, em radianos
	 */
	public static double getBetaOpt(double[] gdm0, double lat, double rho) {
		double vmax = 0.;
		double angMax = 0;
		boolean direction = true;

		// de passos de 2 graus até que o passo seja menor que 0,05 grau
		for (double step = 0.03490658504; step > 0.000872664625997; step /= 2) {
			while (true) {
				double ang = angMax + (direction ? 1. : -1) * step;

				double v = gdm0toGdyBA(gdm0, lat, 0, ang, rho);

				if (v > vmax) {
					vmax = v;
					angMax = ang;
				} else {
					direction = !direction;
					break;
				}
			}
		}
		return angMax;
	}
}
