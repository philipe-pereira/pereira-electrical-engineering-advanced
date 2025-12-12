package br.com.pereiraeng.electricalengineering.advanced.renewable;

import br.com.pereiraeng.math.Polynomial;
import br.com.pereiraeng.math.probability.ProbEstat;

public class Wind {

	/**
	 * Passo de integração das velocidades
	 */
	private static double STEP = 0.5;

	/**
	 * Velocidade máxima considerada para o vento
	 */
	private static double VMAX = 15.;

	/**
	 * Para a fonte de dados da velocidade do vento (<a href=
	 * "http://www.cresesb.cepel.br/atlas_eolico/">Atlas do Potencial Eólico
	 * Brasileiro</a>) os valores foram obtidos a 50 metros de altitude
	 */
	public static double H_REF = 50.;

	/**
	 * Rugosidade da cidade, em metros (<i>FERREIRA, D. G.
	 * "O uso do solo e os padrões de vento: O caso da cidade de Belo Horizonte, MG"
	 * , dissertação de mestrado em Arquitetura/UFMG, Belo Horizonte 2009</i>)
	 */
	public static double Z_0 = 1.2;

	/**
	 * Método utilizado para corrigir a velocidade dos ventos da altura em que
	 * ela foi medida para a altura em que foi instalada a turbina.
	 * <ul>
	 * <li>0 para ajustar da velocidade através da relação logarítmica das
	 * alturas fazendo intervir a rugosidade do terreno. O valor Z_0 = 0.2477
	 * faz com que esse método dê o mesmo resultado do método '1';</i>
	 * <li>1 para o ajuste dos fatores da curva de distribuição;</i>
	 * <li>qualquer outro valor para não se fazer correções.</i>
	 * </ul>
	 */
	private static final int HEIGHT_ADJUSTMENT = 0;

	/**
	 * Função que retorna o total de energia gerada ao longo de um ano para um
	 * gerador eólico instalado em uma cidade (i.e., com o fator de rugosidade
	 * próprio para esse tipo de cálculo, {@link Wind#Z_0}=1.2) e para os
	 * valores dos fatores k e c obtidos a partir do <a
	 * href="http://www.cresesb.cepel.br/atlas_eolico/">Atlas do Potencial
	 * Eólico Brasileiro</a> (i.e., a altura de referência é de
	 * {@link Wind#H_REF}=50 metros).
	 * 
	 * @param k
	 *            vetor com os fatores de forma da distribuição de velocidades
	 *            do vento para cada estação do ano
	 * @param c
	 *            vetor com os fatores de escala da distribuição de velocidades
	 *            do vento para cada estação do ano
	 * @param vStart
	 *            velocidade a partir da qual a turbina começa a girar
	 * @param turbina
	 *            coeficientes do polinômio que ajusta a curva de potência da
	 *            turbina
	 * @param h
	 *            altura da turbina, em metros
	 * @return vetor com as energias geradas ao longo do ano, kWh
	 */
	public static double[] energiaAnual(double[] k, double[] c, double vStart,
			double[] turbina, double h) {
		return energiaAnual(H_REF, k, c, vStart, turbina, h, Z_0);
	}

	/**
	 * Função que retorna o total de energia gerada ao longo de um ano para um
	 * gerador eólico
	 * 
	 * @param h0
	 *            altura de referência das velocidades do vento
	 * @param k
	 *            vetor com os fatores de forma da distribuição de velocidades
	 *            do vento para cada estação do ano
	 * @param c
	 *            vetor com os fatores de escala da distribuição de velocidades
	 *            do vento para cada estação do ano
	 * @param vStart
	 *            velocidade a partir da qual a turbina começa a girar
	 * @param turbina
	 *            coeficientes do polinômio que ajusta a curva de potência da
	 *            turbina
	 * @param h
	 *            altura da turbina, em metros
	 * @param z0
	 *            rugosidade da superfície, em metros
	 * @return vetor com as energias geradas ao longo do ano, kWh
	 */
	public static double[] energiaAnual(double h0, double[] k, double[] c,
			double vStart, double[] turbina, double h, double z0) {
		double[] out = new double[12];

		for (int s = 0; s < 4; s++) {

			// para cada estação do ano
			double em = energiaMensal(h0, k[s], c[s], vStart, turbina, h, z0);
			out[(3 * s + 11) % 12] = em;
			out[3 * s] = em;
			out[3 * s + 1] = em;
		}
		return out;
	}

	/**
	 * Função que retorna o total de energia gerada ao longo de um mês para um
	 * gerador eólico
	 * 
	 * @param h0
	 *            altura de referência das velocidades do vento
	 * @param k
	 *            fator de forma da distribuição de velocidades do vento
	 * @param c
	 *            fator de escala da distribuição de velocidades do vento
	 * @param vStart
	 *            velocidade a partir da qual a turbina começa a girar
	 * @param turbina
	 *            coeficientes do polinômio que ajusta a curva de potência da
	 *            turbina
	 * @param h
	 *            altura da turbina, em metros
	 * @param z0
	 *            rugosidade da superfície, em metros
	 * @return energia gerada ao longo de um mês, em kWh
	 */
	public static double energiaMensal(double h0, double k, double c,
			double vStart, double[] turbina, double h, double z0) {
		double out = 0.;

		// fatores de correção da altura
		double corr = 1.;
		double kh = k;
		double ch = c;

		switch (HEIGHT_ADJUSTMENT) {
		case 0:
			corr = getVcorr(h, h0, z0);
			break;
		case 1:
			kh = getKcorr(kh, h0, h);
			ch = getCcorr(ch, h0, h);
			break;
		default:
			break;
		}

		// vetor de distribuição das velocidades
		double[] dist = distSpeed(kh, ch);
		for (int i = 0; i < dist.length; i++) {
			// velocidade medida
			double vmed = STEP * (i + 0.5);
			// fator de correção (caso se tenha selecionado o método 0)
			double vz = vmed * corr;

			// velocidade de corte a partir da qual a turbina funciona
			if (vz > vStart) {
				double p = Polynomial.p(turbina, vz) * dist[i];
				out += p;
			}
		}
		// 0,73 = 365/12 (dia num mês) * 24 (horas num dia) / 1000 (Wh->kWh)
		return out * 0.73;
	}

	private static double getVcorr(double h, double h0, double z0) {
		return Math.log(h / z0) / Math.log(h0 / z0);
	}

	private static double getKcorr(double k, double h0, double h) {
		return k * (1 - 0.088 * Math.log(h0 / 10))
				/ (1 - 0.088 * Math.log(h / 10));
	}

	private static double getCcorr(double c, double h0, double h) {
		double n = (0.37 - 0.088 * Math.log(c))
				/ (1 - 0.088 * Math.log(h0 / 10));
		return c * Math.pow(h / h0, n);
	}

	/**
	 * Função que retorna o vetor com a integral da densidade de probabilidade
	 * para certas faixas de valores
	 * 
	 * @param k
	 *            fator de forma
	 * @param c
	 *            fator de escala
	 * @return vetor com as integrais
	 */
	private static double[] distSpeed(double k, double c) {
		int pos = (int) (VMAX / STEP);
		double[] out = new double[pos];

		double x0 = 0;
		for (int i = 0; i < pos; i++) {
			double x1 = ProbEstat.distAcumWeibull(STEP * (i + 1), k, c);
			out[i] = x1 - x0;
			x0 = x1;
		}
		return out;
	}
}
