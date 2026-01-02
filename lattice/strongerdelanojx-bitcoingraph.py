
import networkx as nx
import pygeoip


import matplotlib
matplotlib.use('Agg')
import pylab as plt


GRAPH_FILE = '127.0.1.1_l14340.cs.jmu.edu_2018-03-18-06-45-12-700579-bitcoingraph-cleaned.graphml'
GEO_FILE = 'GeoIP.dat'

def load_graph(filename):
    return nx.read_graphml(filename)

def graph_info(graph):
    num_nodes = len(graph.nodes())
    num_edges = len(graph.edges())
    print(f"Number of nodes: {num_nodes}")
    print(f"Number of edges: {num_edges}")
    return num_nodes, num_edges

def degree_info(graph):
    degrees = dict(graph.degree())
    
    max_degree = max(degrees.values())
    min_degree = min(degrees.values())
    
    max_nodes = [node for node, deg in degrees.items() if deg == max_degree]
    min_nodes = [node for node, deg in degrees.items() if deg == min_degree]
    
    print(f"Largest degree: {max_degree}, Nodes: {max_nodes}")
    print(f"Smallest degree: {min_degree}, Nodes: {min_nodes}")
    
    top_10 = sorted(degrees.items(), key=lambda x: x[1], reverse=True)[:10]
    
    return max_degree, max_nodes, min_degree, min_nodes, top_10

def top_10_with_country(graph, top_10_nodes, geoip):
    print("\nTop 10 nodes by degree:")
    for node, deg in top_10_nodes:
        country = geoip.country_name_by_addr(node)
        print(f"IP: {node}, Degree: {deg}, Country: {country}")

def top_countries(graph, geoip, top_n=5):
    country_count = {}
    for node in graph.nodes():
        country = geoip.country_name_by_addr(node) or "Unknown"
        country_count[country] = country_count.get(country, 0) + 1
    
    top_countries_sorted = sorted(country_count.items(), key=lambda x: x[1], reverse=True)[:top_n]
    
    print(f"\nTop {top_n} countries by number of nodes:")
    for country, count in top_countries_sorted:
        print(f"{country}: {count}")

def main():
    graph = load_graph(GRAPH_FILE)
    geoip = pygeoip.GeoIP(GEO_FILE)
    
    graph_info(graph)
    
    max_deg, max_nodes, min_deg, min_nodes, top_10_nodes = degree_info(graph)
    
    top_10_with_country(graph, top_10_nodes, geoip)
    
    top_countries(graph, geoip, top_n=5)

if __name__ == "__main__":
    main()
