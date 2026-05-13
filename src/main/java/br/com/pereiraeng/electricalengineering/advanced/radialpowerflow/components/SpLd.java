package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components;

import java.util.Locale;

import br.com.pereiraeng.math.Complex;
import br.com.pereiraeng.math.Polynomial;

/**
 * Classe dos objetos que representam uma carga do sistema, sendo que ela é
 * especial por poder ser composta pela superposição de uma carga com potência
 * constante, outra com corrente constante e outra com impedância constante
 * 
 * @author Philipe PEREIRA
 *
 */
public class SpLd extends Load {

	/**
	 * porcentagem de corrente em fase constante da carga
	 */
	private double a;

	/**
	 * porcentagem de impedância real constante da carga
	 */
	private double b;

	/**
	 * porcentagem de corrente em quadratura constante da carga
	 */
	private double c;

	/**
	 * porcentagem de impedância imaginária constante da carga
	 */
	private double d;

	public SpLd(int type) {
		super();
		this.setType(type);
	}

	/**
	 * Construtor do objeto que representa a carga especial na ponta do sistema,
	 * podendo ser uma combinação de cargas de potência, corrente ou impedância
	 * constantes
	 * 
	 * @param value potência aparente da carga em valores por unidade
	 * @param type  {@link SpLd#setType(int) comportamento da carga} quando se varia
	 *              a tensão
	 */
	public SpLd(Complex value, int type) {
		super(value);
		this.setType(type);
	}

	/**
	 * Construtor do objeto que representa a carga especial na ponta do sistema,
	 * podendo ser uma combinação de cargas de potência, corrente ou impedância
	 * constantes
	 * 
	 * @param value potência aparente da carga em valores por unidade
	 * @param type  porcentagens comportamentais relativas a tensão da carga
	 */
	public SpLd(Complex value, double[] type) {
		super(value);
		this.set(type[0], type[1], type[2], type[3]);
	}

	// ------------------------- GETTERS N' SETTERS -------------------------

	/**
	 * Função que retorna as porcentagens comportamentais relativas a tensão da
	 * carga
	 * 
	 * @return vetor com as porcentagens de corrente e impedância constantes
	 */
	public double[] get() {
		return new double[] { a, b, c, d };
	}

	/**
	 * Função que estabelece as porcentagens comportamentais relativas a tensão da
	 * carga
	 * 
	 * @param a porcentagem de corrente em fase constante da carga
	 * @param b porcentagem de impedância real constante da carga
	 * @param c porcentagem de corrente em quadratura constante da carga
	 * @param d porcentagem de impedância imaginária constante da carga
	 */
	public void set(double a, double b, double c, double d) {
		this.a = a;
		this.b = b;
		this.c = c;
		this.d = d;
	}

	/**
	 * Função que retorna o tipo de carga em função das porcentagem de composição da
	 * carga
	 * 
	 * @return
	 *         <ol start=-1>
	 *         <li>carga seja mista;</i>
	 *         <li>potência constante;</i>
	 *         <li>corrente constante;</i>
	 *         <li>impedância constante.</i>
	 *         </ol>
	 */
	public int getType() {
		if (a == 1. && c == 1.)
			return 1;
		else if (b == 1. && d == 1.)
			return 2;
		else if (a == 0. && c == 0. && b == 0. && d == 0.)
			return 0;
		return -1;
	}

	/**
	 * Função que define como é o comportamento da carga frente a variações de
	 * tensão
	 * 
	 * @param type
	 *             <ol start=0>
	 *             <li>se for potência constante;</i>
	 *             <li>se for corrente constante;</i>
	 *             <li>se for impedância constante.</i>
	 *             </ol>
	 *             Para qualquer outro valor, a carga será modelada como três cargas
	 *             com mesma potência nominal de cada um dos tipos supracitados.
	 */
	public void setType(int type) {
		switch (type) {
		case 0:
			this.set(0., 0., 0., 0.);
			break;
		case 1:
			this.set(1., 0., 1., 0.);
			break;
		case 2:
			this.set(0., 1., 0., 1.);
			break;
		default:
			this.set(.333, .333, .333, .333);
			break;
		}
	}

	/**
	 * 
	 * @return porcentagem de corrente em fase constante da carga
	 */
	public double getA() {
		return a;
	}

	/**
	 * 
	 * @return porcentagem de impedância real constante da carga
	 */
	public double getB() {
		return b;
	}

	/**
	 * 
	 * @return porcentagem de corrente em quadratura constante da carga
	 */
	public double getC() {
		return c;
	}

	/**
	 * 
	 * @return porcentagem de impedância imaginária constante da carga
	 */
	public double getD() {
		return d;
	}

	/**
	 * 
	 * @param a porcentagem de corrente em fase constante da carga
	 */
	public void setA(double a) {
		this.a = a;
	}

	/**
	 * 
	 * @param b porcentagem de impedância real constante da carga
	 */
	public void setB(double b) {
		this.b = b;
	}

	/**
	 * 
	 * @param c porcentagem de corrente em quadratura constante da carga
	 */
	public void setC(double c) {
		this.c = c;
	}

	/**
	 * 
	 * @param d porcentagem de impedância imaginária constante da carga
	 */
	public void setD(double d) {
		this.d = d;
	}

	/**
	 * Função que estabelece o coeficiente exponencial de variação da potência ativa
	 * com a tensão, ou seja o valor 'n' da relação:<br>
	 * 
	 * P = P0*(V/V0)^n<br>
	 * 
	 * Certos valores de n conduzem a casos bem conhecidos:
	 * <ol start=0>
	 * <li>carga com potência constante;</i>
	 * <li>carga com corrente constante;</i>
	 * <li>carga com impedância constante.</i>
	 * </ol>
	 * 
	 * @param np valor do expoente
	 */
	public void setNp(double np) {
		double[] siz = Polynomial.getPolAprXn(2, np, 1.);
		this.setA(siz[1]);
		this.setB(siz[2]);
	}

	/**
	 * Função que estabelece o coeficiente exponencial de variação da potência
	 * reativa com a tensão, ou seja o valor 'n' da relação:<br>
	 * 
	 * Q = Q0*(V/V0)^n<br>
	 * 
	 * Certos valores de n conduzem a casos bem conhecidos:
	 * <ol start=0>
	 * <li>carga com potência constante;</i>
	 * <li>carga com corrente constante;</i>
	 * <li>carga com impedância constante.</i>
	 * </ol>
	 * 
	 * @param nq valor do expoente
	 */
	public void setNq(double nq) {
		double[] siz = Polynomial.getPolAprXn(2, nq, 1.);
		this.setC(siz[1]);
		this.setD(siz[2]);
	}

	// ------------------------- CALCULATIONS -------------------------

	/**
	 * Função que retorna as grandezas complexas normalizadas de potência, corrente
	 * e impedância constante da carga especial:
	 * 
	 * zl = Vb^2/(Ps+jQs)'/Zb; il = (Ps+jQs)'/Vb/Ib; sl = (Ps+jQs)'/Sb
	 * 
	 * @param sb     potência de base, em VAr
	 * @param vbzbib vetor com:
	 *               <ol start="0">
	 *               <li>tensão de base, em V;</i>
	 *               <li>impedância de base, em Ohms;</i>
	 *               <li>corrente de base, em A.</i>
	 *               </ol>
	 * @return vetor com as grandezas complexas normalizadas
	 */
	public Complex[] getZISnorm(double sb, double[] vbzbib) {
		// potência ativa e reativa nominais da carga
		Complex s0 = this.getValue();
		double P0 = s0.getRe();
		double Q0 = s0.getIm();

		// corrente constante
		double a = this.getA();
		double c = this.getC();

		// impedância constante
		double b = this.getB();
		double d = this.getD();

		// potência constante
		double p = 1 - a - b;
		double q = 1 - c - d;

		// potências complexas nominais conjugadas de cada parcela
		Complex ssC = new Complex(p * P0, -q * Q0);
		Complex siC = new Complex(a * P0, -c * Q0);
		Complex szC = new Complex(b * P0, -d * Q0);

		// impedância, corrente e potências normalizadas
		Complex zl = null;
		if (szC.isNull())
			zl = new Complex(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);
		else
			zl = Complex.mult(Math.pow(vbzbib[0], 2) / vbzbib[1], Complex.inv(szC));
		Complex il = Complex.mult(1 / vbzbib[0] / vbzbib[2], siC);
		Complex sl = Complex.mult(1 / sb, ssC);

		return new Complex[] { zl, il, sl };
	}

	/**
	 * Função que a partir da tensão da carga e de suas características calcula a
	 * corrente que por ela circula
	 * 
	 * @param vl tensão na carga, em pu
	 * @param l  grandezas complexas normalizadas da carga
	 * @return corrente na carga
	 */
	public static Complex getIl(Complex vl, Complex[] l) {
		return Complex.sum(Complex.div(vl, l[0]), Complex.mult(Complex.getUnitVector(vl), l[1]),
				Complex.mult(Complex.mult(1 / vl.getMod2(), vl), l[2]));
	}

	/**
	 * Função que retorna, dentre as soluções obtidas, aquela que seria a melhor
	 * para representar a tensão na carga. O critério utilizado para seleção da
	 * solução é aquela cuja módulo é mais próximo de 1 pu.
	 * 
	 * @param solutions vetor com as soluções
	 * @return solução escolhida
	 */
	public static Complex bestSolution(Complex[] solutions) {
		Complex out = null;
		double min = Double.MAX_VALUE;
		for (int i = 0; i < solutions.length; i++) {
			double dist = Math.abs(solutions[i].getMod() - 1.);
			if (dist < min) {
				out = solutions[i];
				min = dist;
			}
		}
		return out;
	}

	// ------------------------- XML -------------------------

	@Override
	public String getXML() {
		Complex c = getValue();
		return String.format(Locale.US, "<csp name=\"%s\" mod=\"%g\" arg=\"%g\" a=\"%g\" b=\"%g\" c=\"%g\" d=\"%g\"/>",
				super.name != null ? super.name : "", c.getMod(), c.getArg(), this.a, this.b, this.c, this.d);
	}
}
