package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.solver;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import br.com.pereiraeng.electricalcircuit.solving.CircuitCalc;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.ElemRadSist;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.Genr;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.SbSt;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.SpLd;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.Trfm;
import br.com.pereiraeng.math.Complex;
import br.com.pereiraeng.math.Vec;

public class ComplexEqSolutions {

	/**
	 * Função que resolve e dá uma das soluções da equação:
	 * 
	 * |z|^2 + Az* + C = 0
	 * 
	 * que também pode ser escrita como:
	 * 
	 * z = - A - C z/|z|^2
	 * 
	 * @param a     constante complexa A
	 * @param c     constante complexa C
	 * @param outra retorna a outra solução, caso esta exista
	 * @return solução calculada
	 * 
	 *         (-0.5 Math.sqrt(-4 Math.pow( ((-2 * a[1] * b[1] - Math.pow(a[1], 2) *
	 *         a[0] - Math .pow(a[0], 3)) / (2 * (Math.pow(a[1], 2) + Math.pow(
	 *         a[0], 2))) - 0.5 * Math.sqrt((-4 Math.pow(a[0], 2) Math.pow(b[1], 2)
	 *         - 4 Math.pow(a[1], 2) Math.pow(a[0], 2) b[0] - 4 Math.pow(a[0], 4)
	 *         b[0] + 2 Math.pow(a[1], 2) Math.pow(a[0], 4) + Math.pow(a[1], 4) *
	 *         Math.pow(a[0], 2) + Math .pow(a[0], 6)) / Math.pow((Math.pow(a[1], 2)
	 *         + Math .pow(a[0], 2)), 2))), 2) - 4 a[0] ((-2 * a[1] * b[1] -
	 *         Math.pow(a[1], 2) * a[0] - Math .pow(a[0], 3)) / (2 * (Math.pow(a[1],
	 *         2) + Math.pow(a[0], 2))) - 0.5 * Math .sqrt((-4 * Math.pow(a[0], 2)
	 *         Math.pow(b[1], 2) - 4 Math.pow(a[1], 2) * Math.pow(a[0], 2) b[0] - 4
	 *         * Math.pow(a[0], 4) * b[0] + 2 * Math.pow(a[1], 2) Math.pow(a[0], 4)
	 *         + Math.pow(a[1], 4) Math.pow(a[0], 2) + Math.pow(a[0], 6)) /
	 *         Math.pow((Math.pow(a[1], 2) + Math .pow(a[0], 2)), 2))) +
	 *         Math.pow(a[1], 2) - 4 * b[0]) - (a[1]) / 2)
	 */
	public static Complex solveEqS(Complex a, Complex c, boolean outra) {
		a.convert2cartesian();
		c.convert2cartesian();

		double x = (-2 * a.getIm() * c.getIm() - Math.pow(a.getIm(), 2) * a.getRe() - Math.pow(a.getRe(), 3))
				/ (2 * (Math.pow(a.getIm(), 2) + Math.pow(a.getRe(), 2)))
				+ (outra ? -0.5 : 0.5) * Math.sqrt((-4 * Math.pow(a.getRe(), 2) * Math.pow(c.getIm(), 2)
						- 4 * Math.pow(a.getIm(), 2) * Math.pow(a.getRe(), 2) * c.getRe()
						- 4 * Math.pow(a.getRe(), 4) * c.getRe() + 2 * Math.pow(a.getIm(), 2) * Math.pow(a.getRe(), 4)
						+ Math.pow(a.getIm(), 4) * Math.pow(a.getRe(), 2) + Math.pow(a.getRe(), 6))
						/ Math.pow((Math.pow(a.getIm(), 2) + Math.pow(a.getRe(), 2)), 2));

		double y = (a.getIm() * x + c.getIm()) / a.getRe();

		return new Complex(x, y);
	}

	/**
	 * Função que resolve e dá uma das soluções da equação:
	 * 
	 * z = A + B z/|z|
	 * 
	 * @param a     constante complexa A
	 * @param b     constante complexa B
	 * @param outra retorna a outra solução, caso esta exista
	 * @return solução calculada
	 */
	public static Complex solveEqI(Complex a, Complex b, boolean outra) {
		a.convert2cartesian();
		b.convert2cartesian();

		double det = Math.pow(a.getRe(), 2) + Math.pow(a.getIm(), 2) - Math.pow(b.getIm(), 2);

		if (det < 0)
			return null;
		else {
			Complex out = new Complex(det, b.getRe() * b.getIm());

			out = Complex.sum(out, Complex.mult((outra ? -1. : 1.) * Math.sqrt(det), b));

			out = Complex.mult(out, Complex.mult(1. / a.getMod2(), a));

			// confere se a solução é válida

			Complex test = Complex.sum(a, Complex.mult(b, Complex.mult(1 / out.getMod(), out)));

			if (Complex.equals(out, test)) {
				return out;
			} else {
				return null;
			}
		}
	}

	private static final int ITERMAX = 100;

	/**
	 * Função que resolve numericamente e dá uma das soluções da equação:
	 * 
	 * z = A + B z/|z| + C z/|z|^2
	 * 
	 * @param a  constante complexa A
	 * @param b  constante complexa B
	 * @param c  constante complexa C
	 * @param x0 solução inicial do método iterativo
	 * @return solução encontrada
	 */
	public static Complex solveEqSI(Complex a, Complex b, Complex c, Complex x0) {
		double[] x = null;

		double[] x1 = x0.getArray();
		for (int i = 0; i < ITERMAX; i++) {
			x = Vec.sub(x1,
					Vec.transf(
							Vec.inverte2(
									jacobianaSI(x1, a.getRe(), a.getIm(), b.getRe(), b.getIm(), c.getRe(), c.getIm())),
							fSI(x1, a.getRe(), a.getIm(), b.getRe(), b.getIm(), c.getRe(), c.getIm())));
			if (Vec.equals(x, x1))
				return new Complex(x);
			else
				x1 = x;
		}
		return null;
	}

	private static double[] fSI(double[] x, double a, double b, double c, double d, double e, double f) {
		double[] out = new double[2];

		double n2 = x[0] * x[0] + x[1] * x[1];
		double n = Math.sqrt(n2);

		out[0] = a - x[0] + (c * x[0] - d * x[1]) / n + (e * x[0] - f * x[1]) / n2;

		out[1] = b - x[1] + (d * x[0] + c * x[1]) / n + (e * x[1] + f * x[0]) / n2;

		return out;
	}

	private static double[][] jacobianaSI(double[] x, double a, double b, double c, double d, double e, double f) {
		double[][] out = new double[2][2];

		double n = Math.hypot(x[0], x[1]);
		double n3 = Math.pow(n, 3);
		double n4 = n3 * n;

		double x2 = Math.pow(x[0], 2);
		double y2 = Math.pow(x[1], 2);
		double xy = x[0] * x[1];

		out[0][0] = -1 + (y2 * c + d * xy) / n3 + (y2 * e + x[0] * (-e * x[0] + 2 * f * x[1])) / n4;

		out[0][1] = (-x2 * d - c * xy) / n3 + (-x2 * f - x[1] * (-f * x[1] + 2 * e * x[0])) / n4;

		out[1][0] = (y2 * d - c * xy) / n3 + (y2 * f - x[0] * (f * x[0] + 2 * e * x[1])) / n4;

		out[1][1] = -1 + (x2 * c - d * xy) / n3 + (x2 * e - x[1] * (e * x[1] + 2 * f * x[0])) / n4;

		return out;
	}

	/**
	 * Função que resolve numericamente a equação:
	 * 
	 * z = A + B z/|z| + C z/|z|^2
	 * 
	 * @param A constante complexa A
	 * @param B constante complexa B
	 * @param C constante complexa C
	 * @return vetor com as soluções
	 */
	public static Complex[] solveEq(Complex A, Complex B, Complex C) {
		// **** soluções iniciais do problema (seeds) ****

		Complex[] x0 = new Complex[5];

		// para impedância constante
		x0[0] = new Complex(A);

		// para corrente constante
		x0[1] = ComplexEqSolutions.solveEqI(A, B, false);
		x0[2] = ComplexEqSolutions.solveEqI(A, B, true);

		// para potência aparente constante
		x0[3] = ComplexEqSolutions.solveEqS(Complex.mult(-1, A), Complex.mult(-1, C), true);
		x0[4] = ComplexEqSolutions.solveEqS(Complex.mult(-1, A), Complex.mult(-1, C), false);

		// **** soluções do problema ****

		// lista de candidatas
		Complex[] sols = new Complex[5];

		int s = 0;
		for (int i = 0; i < x0.length; i++) {
			if (x0[i] != null) {
				Complex sol = ComplexEqSolutions.solveEqSI(A, B, C, x0[i]);
				boolean newSolution = true;
				// procura na lista se essa solução já foi encontrada
				for (int k = 0; k < s; k++)
					newSolution &= !sols[k].equals(sol);
				// se for uma solução nova (i.e. que já não tinha sido achada
				// antes) adiciona-se a lista
				if (newSolution && sol != null)
					sols[s++] = sol;
			}
		}

		Complex[] solsFound = Arrays.copyOf(sols, s);
		return solsFound;
	}

	/**
	 * 
	 * @param elems
	 * @param f       frequência, em Hz
	 * @param sb      potência de base, em MVA
	 * @param vbzbibs lista com as tensões, impedâncias e correntes de base
	 * @param stock   <code>true</code> para se calcular os fasores de tensão e
	 *                corrente em todos os elementos e guardar os valores obtidos
	 *                nos objetos, <code>false</code> senão
	 * @return vetor com uma ou duas posições, com os fasores de tensão na carga
	 */
	public static Complex[] solve(List<ElemRadSist> elems, double f, double sb, List<double[]> vbzbibs, boolean stock) {
		// **** valores de base no barramento infinito ****
		Iterator<double[]> itb = vbzbibs.iterator();
		double[] vbzbib = itb.next();

		// **** elemento na extremidade - gerador ****

		Iterator<ElemRadSist> its = elems.iterator();

		double vpu = ((Genr) its.next()).getTensao();

		// **** matrizes de cada um dos componentes ****
		Complex[][][] mat = new Complex[elems.size() - 2][][];

		int i = 0;
		SpLd ce = null;
		while (true) {
			ElemRadSist es = its.next();

			if (es instanceof SpLd) {
				ce = (SpLd) es;
				break;
			}

			mat[i] = es.getMatrix(f, sb, vbzbib);

			if (es instanceof Trfm)
				// se for um transformador, após ele os valores de base mudam
				// (exceto o da potência de base)
				vbzbib = itb.next();

			i++;
		}

		// **** composição das matrizes para os quadripolos em cascata ****

		Complex[][] syst = Complex.idComplex(2);
		for (i = 0; i < mat.length; i++)
			syst = Vec.mult(mat[i], syst);

		// troca de variáveis da entrada pela de saída das matrizes em série
		Complex[][] h = Vec.aInv2h(syst);

		// **** elemento na outra extremidade - carga especial ****

		Complex[] l = ce.getZISnorm(sb, vbzbib);

		// **** montando equação na forma z = A + B z/|z| + C z/|z|^2 ****

		Complex v0 = new Complex(vpu, 0.);

		Complex den = Complex.sub(new Complex(1., 0), Complex.div(h[0][1], l[0]));

		Complex A = Complex.div(Complex.mult(h[0][0], v0), den);
		Complex B = Complex.div(Complex.mult(h[0][1], l[1]), den);
		Complex C = Complex.div(Complex.mult(h[0][1], l[2]), den);

		// **** solucionando a equação ****

		Complex[] solutions = ComplexEqSolutions.solveEq(A, B, C);

		if (stock) {
			if (solutions.length > 0) {
				// se há soluções para o problema

				// solução válida é a tensão de maior módulo
				Complex vl = new Complex();
				for (int j = 0; j < solutions.length; j++) {
					if (solutions[j].getMod() > vl.getMod())
						vl = solutions[j];
				}
				// corrente na carga
				Complex il = SpLd.getIl(vl, l);
				// corrente no barramento
				Complex i0 = Complex.sum(Complex.mult(h[1][0], v0), Complex.mult(h[1][1], il));
				// vetor com a tensão e corrente em cada um dos elementos
				Complex[] vi0 = new Complex[] { v0, i0 };

				// calcular em todos os elementos

				its = elems.iterator();
				its.next();
				i = 0;
				while (its.hasNext()) {
					ElemRadSist es = its.next();
					es.setViIn(vi0);
					if (i < mat.length)
						vi0 = Vec.transf(mat[i], vi0);
					if (es instanceof SbSt)
						((SbSt) es).solve(vi0[1]);
					i++;
				}

				// aproveita para conferir por meio do cálculo da potência
				// aparente complexa na carga
				Complex sl0 = CircuitCalc.getS(vi0[0], vi0[1]);
				Complex sl = CircuitCalc.getS(vl, il);
				if (!sl.equals(sl0))
					System.err.println("Solução obtida não satisfaz a equação");
			} else {
				// se não achou solução, zera tudo
				its = elems.iterator();
				its.next();
				while (its.hasNext()) {
					ElemRadSist es = its.next();
					es.setViIn(null);
					if (es instanceof SbSt)
						((SbSt) es).solve(null);
				}
			}
		}
		return solutions;
	}
}
