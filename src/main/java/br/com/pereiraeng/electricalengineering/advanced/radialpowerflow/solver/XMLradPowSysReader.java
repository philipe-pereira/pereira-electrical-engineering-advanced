package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.solver;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.ElemRadSist;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.Genr;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.Load;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.RaCp;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.SbSt;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.SpLd;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.TrLn;
import br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components.Trfm;
import br.com.pereiraeng.math.Complex;
import br.com.pereiraeng.xml.XMLadapter;

public class XMLradPowSysReader extends XMLadapter {

	private List<ElemRadSist> circuit;

	public List<ElemRadSist> getCircuit() {
		return circuit;
	}

	// =============================== LEITURA ===============================

	private transient ElemRadSist elem;

	private transient Stack<SbSt> subSist;

	private transient double v;

	@Override
	public void startDocument() throws SAXException {
		circuit = new LinkedList<>();
	}

	@Override
	public void startElement(String qName, Attributes atts) {
		switch (qName) {
		case "gen":
			// gerador de tensão ideal/barramento infinito
			this.v = Double.parseDouble(atts.getValue("v"));
			Genr g = new Genr(Double.parseDouble(atts.getValue("vpu")), v, Double.parseDouble(atts.getValue("f")),
					Double.parseDouble(atts.getValue("sb")));
			elem = g;
			break;
		case "ltr":
			// linha de transmissão
			String r1s = atts.getValue("r1");
			TrLn l = null;
			if (r1s != null)
				l = new TrLn(Double.parseDouble(r1s), Double.parseDouble(atts.getValue("x1")),
						Double.parseDouble(atts.getValue("b1")));
			else
				l = new TrLn(Double.parseDouble(atts.getValue("L")), RadSysBuilder.FG,
						Double.parseDouble(atts.getValue("r")), Double.parseDouble(atts.getValue("l")),
						Double.parseDouble(atts.getValue("c")), Double.parseDouble(atts.getValue("g")),
						Integer.parseInt(atts.getValue("mod")));
			elem = l;
			break;
		case "trf":
			// transformador
			double v2 = Double.parseDouble(atts.getValue("v2"));
			Trfm t = new Trfm(v, v2, Double.parseDouble(atts.getValue("sn")),
					new Complex(Double.parseDouble(atts.getValue("r1")), Double.parseDouble(atts.getValue("l1"))),
					new Complex(Double.parseDouble(atts.getValue("r2")), Double.parseDouble(atts.getValue("l2"))),
					new Complex(Double.parseDouble(atts.getValue("rc")), Double.parseDouble(atts.getValue("lc"))),
					Double.parseDouble(atts.getValue("a")));
			this.v = v2;
			elem = t;
			break;
		case "cre":
			// compensador de reativos
			RaCp r = new RaCp(atts.getValue("type").equals("C"), atts.getValue("conn").equals("sh"),
					Double.parseDouble(atts.getValue("q")));
			r.setActive(atts.getValue("act").equals("Y"));
			elem = r;
			break;
		case "crg":
			// carga de impedância constante
			Load c = new Load(new Complex(Double.parseDouble(atts.getValue("mod")),
					Double.parseDouble(atts.getValue("arg")), false));
			elem = c;
			break;
		case "csp":
			// carga especial
			SpLd s = new SpLd(
					new Complex(Double.parseDouble(atts.getValue("mod")), Double.parseDouble(atts.getValue("arg")),
							false),
					new double[] { Double.parseDouble(atts.getValue("a")), Double.parseDouble(atts.getValue("b")),
							Double.parseDouble(atts.getValue("c")), Double.parseDouble(atts.getValue("d")) });
			elem = s;
			break;
		case "sub":
			// subsistema
			SbSt u = new SbSt();
			u.setCarga(new Complex(Double.parseDouble(atts.getValue("mod")), Double.parseDouble(atts.getValue("arg")),
					false));
			if (subSist == null)
				subSist = new Stack<>();
			subSist.push(u);
			break;
		}

		if (elem != null) {
			// identificador do elemento
			String name = atts.getValue("name");
			elem.setName(name);

			// ou o elemento está no circuito principal ou numa derivação
			if (subSist == null ? true : subSist.size() == 0)
				circuit.add(elem);
			else
				subSist.peek().add(elem);
		}
	}

	@Override
	public void characters(String s) {
	}

	@Override
	public void endElement(String qName) {
		switch (qName) {
		case "sub":
			// subsistema
			SbSt sub = subSist.pop();
			if (subSist.size() == 0)
				circuit.add(sub);
			else
				subSist.peek().add(sub);
			break;
		default:
			elem = null;
			break;
		}
	}

	@Override
	public void endDocument() throws SAXException {
	}

	// =============================== ESCRITA ===============================

	public static String writeXML(Collection<ElemRadSist> elems) {
		// cabeçalho
		String content = "<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n<system>\n";

		// nós
		for (ElemRadSist ec : elems)
			content += ec.getXML() + "\n";

		// encerra XML
		content += "</system>";
		return content;
	}
}
