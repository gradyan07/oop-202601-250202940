import numpy as np                                   # library untuk perhitungan angka/array
import matplotlib.pyplot as plt                      # library untuk menampilkan grafik
from matplotlib.colors import to_rgb                 # mengubah nama warna menjadi nilai RGB
from mpl_toolkits.mplot3d.art3d import Poly3DCollection  # untuk menggambar sisi (face) 3D

N = 60                                               # jumlah sisi lingkaran (makin besar makin halus)
CAHAYA = np.array([0.5, -0.6, 0.8]) / np.linalg.norm([0.5, -0.6, 0.8])  # arah cahaya (dinormalkan)


def lingkaran(r, z):                                 # membuat titik-titik (vertex) lingkaran
    return [[r * np.cos(2 * np.pi * i / N),          # koordinat X
             r * np.sin(2 * np.pi * i / N),          # koordinat Y
             z] for i in range(N)]                   # koordinat Z (ketinggian)


def silinder(r, tinggi, z0):                         # membuat vertex (v) dan face (f) silinder
    v = lingkaran(r, z0) + lingkaran(r, z0 + tinggi) + [[0, 0, z0], [0, 0, z0 + tinggi]]  # lingkaran bawah, atas, pusat bawah, pusat atas
    f = []                                           # daftar face (isinya indeks vertex)
    for i in range(N):
        j = (i + 1) % N                              # titik berikutnya (kembali ke 0 di akhir)
        f.append([i, j, N + j, N + i])               # sisi samping (persegi panjang)
        f.append([2 * N, j, i])                      # tutup alas (segitiga)
        f.append([2 * N + 1, N + i, N + j])          # tutup atas (segitiga)
    return np.array(v, dtype=float), f


def kerucut(r, tinggi, z0):                          # membuat vertex (v) dan face (f) kerucut
    v = lingkaran(r, z0) + [[0, 0, z0 + tinggi], [0, 0, z0]]  # lingkaran alas, puncak, pusat alas
    f = []
    for i in range(N):
        j = (i + 1) % N
        f.append([i, j, N])                          # sisi miring (segitiga ke puncak)
        f.append([N + 1, j, i])                      # tutup alas (segitiga ke pusat alas)
    return np.array(v, dtype=float), f


def gambar(ax, v, f, warna):                         # menggambar objek ke grafik 3D
    dasar = np.array(to_rgb(warna))                  # warna dasar dalam RGB
    poligon, warna_face = [], []
    for face in f:
        p = v[face]                                  # ambil 3-4 titik milik face ini
        n = np.cross(p[1] - p[0], p[2] - p[0])       # vektor normal (arah tegak lurus face)
        n = n / (np.linalg.norm(n) + 1e-9)           # normalkan panjangnya jadi 1
        terang = 0.45 + 0.55 * abs(np.dot(n, CAHAYA))  # tingkat terang sesuai arah cahaya
        poligon.append(p)
        warna_face.append(np.clip(dasar * terang, 0, 1))  # warna akhir (dibatasi 0-1)
    ax.add_collection3d(Poly3DCollection(poligon, facecolors=warna_face, edgecolors="none"))


T = np.array([0, 0, 0])                              # vektor translasi (nanti diganti [5, 3, 2])

v1, f1 = silinder(0.5, 2, 0)                         # batang: radius 0,5, tinggi 2, mulai z=0
v2, f2 = kerucut(3, 4, 2)                            # daun tingkat 1: radius 3, tinggi 4, mulai z=2
v3, f3 = kerucut(2.5, 3.5, 4.5)                      # daun tingkat 2: radius 2,5, tinggi 3,5, mulai z=4,5 (menumpuk di daun 1)

ax = plt.figure(figsize=(7, 7)).add_subplot(projection="3d")  # buat jendela dan sumbu 3D
gambar(ax, v1 + T, f1, "saddlebrown")                # gambar batang (cokelat) + translasi
gambar(ax, v2 + T, f2, "royalblue")                  # gambar daun tingkat 1 (biru) + translasi
gambar(ax, v3 + T, f3, "forestgreen")                # gambar daun tingkat 2 (hijau) + translasi

ax.set_xlim(-4, 4)                                   # rentang sumbu X
ax.set_ylim(-4, 4)                                   # rentang sumbu Y
ax.set_zlim(0, 8)                                    # rentang sumbu Z
ax.set_box_aspect((1, 1, 1))                         # skala tiap sumbu sama
ax.set_xlabel("X")                                   # label sumbu X
ax.set_ylabel("Y")                                   # label sumbu Y
ax.set_zlabel("Z")                                   # label sumbu Z
ax.view_init(elev=20, azim=-60)                      # sudut pandang kamera
plt.show()                                           # tampilkan grafik