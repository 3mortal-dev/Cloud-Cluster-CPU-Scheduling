import re
import matplotlib.pyplot as plt
from matplotlib.ticker import MaxNLocator


def parse(text):
    # picks out every "(number, number)" pair and ignores everything else
    pairs = re.findall(r"\((-?\d+(?:\.\d+)?),\s*(-?\d+(?:\.\d+)?)\)", text)
    return [(float(x), float(y)) for x, y in pairs]


def plot(series, xlabel, ylabel, title, out):
    plt.figure(figsize=(8, 5))
    for label, text in series.items():
        pts = parse(text)
        plt.plot(
            [p[0] for p in pts],
            [p[1] for p in pts],
            marker="o",
            markersize=4,
            label=label,
        )
    plt.xlabel(xlabel)
    plt.ylabel(ylabel)
    plt.title(title)
    plt.grid(True, alpha=0.3)
    plt.gca().xaxis.set_major_locator(MaxNLocator(integer=True))
    if len(series) > 1:
        plt.legend()
    plt.tight_layout()
    plt.savefig(out, dpi=200)  # use this PNG in your report
    plt.show()


# paste the program's output between the triple quotes
points = """
{(1, 13.250), (2, 20.000), (3, 21.500), (4, 19.000), (5, 14.000), (6, 12.000), (7, 8.500), 
(8, 8.500), (9, 8.500), (10, 8.500), (11, 8.500), (12, 8.500), (13, 8.500), (14, 8.500), (15, 8.500)}
"""

plot(
    {"CS = 1": points},
    xlabel="Quantum Time",
    ylabel="Average Waiting Time",
    title="Test Case 3: Quantum Time vs. Average Waiting Time",
    out="Java/Graphs/T3_Q_W.png",
)
