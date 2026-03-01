import json
import os

input_file = r"C:\Users\jsanc\Downloads\search patogen.customization"
output_file = r"c:\Users\jsanc\Proyectos IA\GrafisTencia\taxoGrafo\src\main\assets\taxonomia_patogenos.json"

print(f"Leyendo datos desde {input_file}...")
with open(input_file, 'r', encoding='utf-8') as f:
    raw_data = json.load(f)

items = raw_data.get('results', {})

# Estructura del árbol destino
# Root -> Domain -> Type -> Item
domains = {
    "Virus": "Virus",
    "Bacteria": "Bacteria",
    "Fungus": "Eukaryota",
    "Parasite": "Eukaryota",
    "Prion": "Virus", # Simplification or separate domain
    "Protein": "Virus"
}

# The actual standard taxonomy needs Genus, Species etc.
# But ePathogen lists are flat species/strains mostly. 
# We will build a synthetic hierarchy based on Pathogen Type and first word of name (as Genus proxy)

tree_root = {
    "id": "tax_root",
    "scientificName": "Patógenos de Interés Humano",
    "commonName": "Base de Datos ePATHogen",
    "rank": "ROOT",
    "description": "Patógenos de ePATHogen procesados offline.",
    "children": []
}

type_nodes = {}

def parse_risk_group(rg_str):
    if not rg_str: return None
    if isinstance(rg_str, str) and rg_str.startswith("RG"):
        try:
            return int(rg_str[2:])
        except:
            return None
    return None

for item_id, item_data in items.items():
    p_type = item_data.get('type')
    # Ahora incluimos Toxinas y Fungus, Parasitos, etc. Todo tipo de agente biológico
    if p_type not in ["Virus", "Bacteria", "Fungus", "Parasite", "Prion", "Toxin", "Protein", "Cell Line"]:
        continue
        
    p_name = item_data.get('name', 'Unknown')
    h_risk = parse_risk_group(item_data.get('HumanRiskGroup'))
    a_risk = parse_risk_group(item_data.get('AnimalRiskGroup'))
    
    # Normalizamos Type para agrupar mejor (ej. Protein/Prion -> Prion, Toxin -> Toxin)
    normalized_type = p_type
    if normalized_type in ["Protein"]: normalized_type = "Prion"
    
    # Get or create DOMAIN node (Type)
    if normalized_type not in type_nodes:
        domain_node = {
            "id": f"dom_{normalized_type.lower().replace(' ', '_')}",
            "scientificName": normalized_type,
            "rank": "DOMAIN",
            "pathogenType": normalized_type,
            "children": []
        }
        type_nodes[normalized_type] = domain_node
        tree_root["children"].append(domain_node)
        
    # Indice Alfabético para no sobrecargar el árbol de UI (A, B, C...)
    first_letter = p_name[0].upper() if p_name else "Misc"
    if not first_letter.isalpha(): first_letter = "#"
    
    index_node = next((c for c in type_nodes[normalized_type]["children"] if c["scientificName"] == f"Índice {first_letter}"), None)
    if not index_node:
        index_node = {
            "id": f"idx_{normalized_type.lower()}_{first_letter}",
            "scientificName": f"Índice {first_letter}",
            "rank": "KINGDOM", # Usamos KINGDOM como hack visual para agrupar alfabéticamente
            "children": []
        }
        type_nodes[normalized_type]["children"].append(index_node)
        
    # Proxy for Genus (first word of name, unless virus/toxin)
    if normalized_type in ["Virus", "Prion", "Toxin", "Cell Line"]:
        genus_name = p_name.split()[0] if p_name.split() else "Unknown" # Agrupar por primera palabra incluso en virus para evitar listas de miles
    else:
        parts = p_name.split()
        genus_name = parts[0] if parts else "Unknown"
        
    genus_node = next((c for c in index_node["children"] if c["scientificName"] == genus_name), None)
    if not genus_node:
        genus_node = {
            "id": f"gen_{genus_name.lower().replace(' ', '_')}_{normalized_type.lower()}",
            "scientificName": genus_name,
            "rank": "GENUS",
            "children": []
        }
        index_node["children"].append(genus_node)
        
    # Species node
    species_node = {
        "id": f"sp_{item_id}",
        "scientificName": p_name,
        "rank": "SPECIES",
        "riskGroup": h_risk if h_risk is not None else a_risk, # Mostrar el mayor riesgo o el que exista
    }
    
    # Si tiene riesgo animal y humano diferente, agregar la descripcion
    desc = []
    if h_risk: desc.append(f"Riesgo Humano: RG{h_risk}")
    if a_risk: desc.append(f"Riesgo Animal: RG{a_risk}")
    if desc:
        species_node["description"] = " | ".join(desc)
    
    genus_node["children"].append(species_node)

# Clean up empty genera
for p_type, domain_node in type_nodes.items():
    domain_node["children"] = [g for g in domain_node["children"] if len(g["children"]) > 0]
    
# Clean up empty domains
tree_root["children"] = [d for d in tree_root["children"] if len(d["children"]) > 0]

print(f"Escribiendo árbol optimizado en {output_file}...")
with open(output_file, 'w', encoding='utf-8') as f:
    json.dump([tree_root], f, indent=2, ensure_ascii=False)

print("¡Procesamiento finalizado exitosamente!")
