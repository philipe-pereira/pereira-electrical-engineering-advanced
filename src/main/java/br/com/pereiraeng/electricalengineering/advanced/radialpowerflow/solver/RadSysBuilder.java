package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.solver;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import javax.swing.tree.DefaultMutableTreeNode;

import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.ElemRadSist;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.Genr;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.Load;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.RaCp;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.SbSt;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.SpLd;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.TrLn;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.Trfm;
import br.com.pereiraeng.graph.Edge;
import br.com.pereiraeng.graph.EdgeObject;
import br.com.pereiraeng.graph.GraphUtils;
import br.com.pereiraeng.graph.VertexObject;
import br.com.pereiraeng.math.Complex;

/**
 * Classe das funções que constroem um sistema radial (com os objetos de
 * {@link RadSysAnalysis} a partir de uma árvore que contém um vetor de objetos
 * com as propriedades dos equipamentos
 * 
 * @author Philipe PEREIRA
 *
 */
public class RadSysBuilder {

	/**
	 * frequência da rede
	 */
	public static final double FG = 60.;

	/**
	 * potência de base usada no Anarede
	 */
	public static final double SB = 1E8;

	public static List<ElemRadSist> buildRadSys(DefaultMutableTreeNode leaf) {
		Object[] path = leaf.getPath();
		LinkedList<ElemRadSist> out = new LinkedList<ElemRadSist>();

		// elementos obrigatórios - GERADOR IDEAL
		DefaultMutableTreeNode root = (DefaultMutableTreeNode) path[1];
		VertexObject vo = (VertexObject) root.getUserObject();
		Object[] br = (Object[]) vo.getUserObject();
		double v = (double) br[2];
		Genr es0 = new Genr(1., v, FG, SB);
		es0.setName((String) br[1]);
		out.add(es0);

		for (int i = 1; i < path.length - 1; i++)
			v = addElement((DefaultMutableTreeNode) path[i], (DefaultMutableTreeNode) path[i + 1], v, out);

		// elemento obrigatórios - CARGA PERSONALIZADA
		Object[] lastBr = (Object[]) ((VertexObject) ((DefaultMutableTreeNode) path[path.length - 1]).getUserObject())
				.getUserObject();
		getElemBr(lastBr, out, 0);
		return out;
	}

	private static double addElement(DefaultMutableTreeNode node, DefaultMutableTreeNode next, double v,
			List<ElemRadSist> listElems) {
		// barra

		VertexObject vo1 = (VertexObject) node.getUserObject();
		Object[] br = (Object[]) vo1.getUserObject();

		// ver se tem bancos de capacitores, reatores ou cargas
		getElemBr(br, listElems, next == null ? 2 : 1);

		// próximo passo a partir dessa barra:
		// - se houver mais de um caminho, cria uma derivação
		// - se houver só um caminho ou nenhum, deixa acabar
		int count = node.getChildCount();
		if (count > 1) {
			for (int j = 0; j < count; j++) {
				DefaultMutableTreeNode child = (DefaultMutableTreeNode) node.getChildAt(j);
				if (!child.equals(next)) {
					// se tem um filho que não segue o caminho
					// principal, é uma derivação do sistema
					SbSt sub = new SbSt();

					VertexObject vod = (VertexObject) child.getUserObject();
					Object[] obj = (Object[]) vod.getUserObject();
					double vd = (double) obj[2];

					ElemRadSist es = edges2elem(v, vd, vo1, vod);
					sub.add(es);

					setSubSystem(vd, sub, child);
					sub.setName("para " + obj[1]);
					listElems.add(sub);
				}
			}
		}

		double v2 = Double.NaN;
		if (next != null) {
			VertexObject vo2 = (VertexObject) next.getUserObject();
			v2 = (double) ((Object[]) vo2.getUserObject())[2];

			ElemRadSist es = edges2elem(v, v2, vo1, vo2);
			listElems.add(es);
		}

		return v2;
	}

	private static ElemRadSist edges2elem(double v1, double v2, VertexObject vo1, VertexObject vo2) {
		ElemRadSist out = null;

		Collection<? extends Edge> edges = GraphUtils.getEdges(vo1, vo2);
		Object[][] params = new Object[edges.size()][];
		int i = 0;
		for (Edge edge : edges)
			params[i++] = (Object[]) ((EdgeObject) edge).getUserObject();

		boolean trf = ((double) params[0][5]) != 0;
		if (trf) {
			// se tem tap, é trafo

			Trfm trfm = null;
			for (int j = 0; j < params.length; j++) {
				Object[] prms = params[j];
				Trfm trfm1 = new Trfm(v1, v2, SB, new Complex(0, (double) prms[3] / 100.), new Complex(), null,
						1. / (double) prms[5]);
				if (trfm == null)
					trfm = trfm1;
				else
					trfm = Trfm.paralell(trfm, trfm1);
			}
			out = trfm;
		} else {
			// se não, é linha

			double vb2 = Math.pow(v2, 2);
			double zb = vb2 / SB;

			assert v2 == v1;

			TrLn trln = null;
			for (int j = 0; j < params.length; j++) {
				Object[] prms = params[j];
				TrLn trln1 = new TrLn((double) prms[2] * zb / 100., (double) prms[3] * zb / 100.,
						(double) prms[4] * 1E6 / vb2);
				if (trln == null)
					trln = trln1;
				else
					trln = TrLn.paralell(trln, trln1);
			}
			out = trln;
		}

		return out;
	}

	private static void setSubSystem(double v, SbSt der, DefaultMutableTreeNode node) {
		while (node != null) {
			// pega sempre o primeiro filho até chegar numa folha (os demais
			// filhos dos nós serão ramificações)
			DefaultMutableTreeNode next = null;
			if (!node.isLeaf())
				next = (DefaultMutableTreeNode) node.getFirstChild();
			v = RadSysBuilder.addElement(node, next, v, der.getList());
			node = next;
		}
	}

	private static void getElemBr(Object[] br, List<ElemRadSist> listElems, int esp) {
		Object[] shunt = (Object[]) br[5];
		if (shunt != null)
			listElems.add(new RaCp(true, true, (int) shunt[0] * (double) shunt[2] * 1.E6));

		double lp = (double) br[3], lq = (double) br[4];
		if (lp > 0. || lq > 0.) {
			Load es = null;

			if (esp == 0) {
				es = new SpLd(0);
				listElems.add(es);
			} else if (esp == 1) {
				es = new Load();
				listElems.add(es);
			} else if (esp == 2)
				es = (Load) listElems.get(listElems.size() - 1);

			es.setName((String) br[1]);
			es.setCarga(lp * 1E6, lq * 1E6);
		}
	}
}
