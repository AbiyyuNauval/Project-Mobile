from pathlib import Path
import re
import shutil
from docx import Document
from docx.shared import Inches, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH

ROOT = Path('D:/Abiyyu_3TIA')
WORK = ROOT / 'tmp/report_modul9'
OUT = ROOT / 'output/laporan'
images = {
    'profil': '57d9279c-7629-4622-b744-e020f3955dca',
    'cari_semua': 'bf484c3b-885e-4082-8750-6b96305e0290',
    'cari_smp': '9e6ebdde-5b94-4d60-9ea7-306c53a588b2',
    'beranda': 'de778171-ce9b-4450-b071-3afb59476806',
    'tutorial1': '474c2ac8-ca25-4a00-8dbb-424c5e3eea5c',
    'tutorial2': 'c01a4c32-78da-4bdb-8b24-ba86420b40c1',
    'tutorial3': '02d27f61-fa6c-40f3-8eb9-ea918421bc11',
}
assets = WORK / 'hasil_aplikasi'
assets.mkdir(exist_ok=True)
for key, suffix in images.items():
    source = Path('C:/Users/nowan/AppData/Local/Temp') / f'codex-clipboard-{suffix}.png'
    target = assets / f'{key}.png'
    shutil.copy2(source, target)
    images[key] = target

doc = Document(OUT / 'Draf_Laporan_Pertemuan_9_TanyaBareng.docx')

def find(prefix):
    return next(p for p in doc.paragraphs if p.text.startswith(prefix))

def remove(p):
    p._element.getparent().remove(p._element)

def before(anchor, text='', style=None):
    return anchor.insert_paragraph_before(text,style)

def title(anchor, text, newpage=True):
    para=before(anchor,text,'Heading 2')
    para.paragraph_format.page_break_before=newpage
    para.paragraph_format.space_before=Pt(0)
    return para

def shot(anchor, key, caption, height=6.2):
    para=before(anchor)
    para.alignment=WD_ALIGN_PARAGRAPH.CENTER
    para.paragraph_format.keep_with_next=True
    para.paragraph_format.space_after=Pt(3)
    pic=para.add_run().add_picture(str(images[key]),height=Inches(height))
    pic._inline.docPr.set('descr',caption)
    cap=before(anchor,'Gambar 0. '+caption,'Caption')
    cap.alignment=WD_ALIGN_PARAGRAPH.CENTER
    cap.paragraph_format.keep_with_next=False

# Dokumentasi pilihan jenjang ditambahkan setelah pembahasan ChipGroup.
anchor=find('Hasil pilihan ChipGroup')
title(anchor,'Hasil pilihan ChipGroup')
before(anchor,'Dua tampilan halaman Cari memperlihatkan pilihan jenjang yang berbeda. Pada gambar kiri, chip Semua berwarna hijau dan memiliki ikon centang. Pada gambar kanan, penanda tersebut berpindah ke SMP, sedangkan Semua kembali ke tampilan biasa.')
para=before(anchor)
para.alignment=WD_ALIGN_PARAGRAPH.CENTER
para.paragraph_format.keep_with_next=True
para.paragraph_format.space_after=Pt(4)
for index,key in enumerate(('cari_semua','cari_smp')):
    if index: para.add_run('    ')
    pic=para.add_run().add_picture(str(images[key]),height=Inches(5.9))
    pic._inline.docPr.set('descr','Halaman Cari dengan chip '+('Semua' if index==0 else 'SMP')+' terpilih')
cap=before(anchor,'Gambar 0. Pilihan Semua pada gambar kiri dan SMP pada gambar kanan.','Caption')
cap.alignment=WD_ALIGN_PARAGRAPH.CENTER
before(anchor,'Daftar mata pelajaran masih sama pada kedua tampilan. Hasil ini sesuai lingkup implementasi: chip dapat dipilih, sementara filter data belum diterapkan.')
remove(anchor)

# Satu screenshot Profil mendokumentasikan wave dan tiga kartu lencana.
anchor=find('Hasil header profil')
before(anchor,'Hasil header wave ditampilkan bersama susunan lencana pada bagian Hasil halaman Profil.')
remove(anchor)
anchor=find('Hasil susunan lencana')
title(anchor,'Hasil halaman Profil')
before(anchor,'Header hijau membentuk gelombang di atas kartu statistik. Di bawahnya, lencana Penjawab Pertama, 5× Terbaik, dan Rajin 7 Hari tersusun dalam satu baris dengan tiga kolom.')
shot(anchor,'profil','Header wave dan susunan tiga lencana pada halaman Profil.',height=6.7)
remove(anchor)

# Screenshot Beranda menunjukkan posisi tombol untuk membuka tutorial.
anchor=find('7 Tombol Lewati')
title(anchor,'Hasil menu tutorial pada Beranda')
before(anchor,'Ikon informasi terlihat pada toolbar Beranda, di sebelah ikon notifikasi. Ikon ini merupakan item action_tutorial yang pada kode membuka TutorialActivity melalui Intent. Chip Semua juga terlihat sebagai pilihan awal pada kelompok mata pelajaran.')
shot(anchor,'beranda','Ikon informasi dan pilihan chip awal pada halaman Beranda.',height=6.6)

# Tiga screenshot tutorial menggantikan seluruh tempat gambar pada draf.
items=[
    ('Tutorial halaman pertama','tutorial1','Halaman pertama memperkenalkan cara mengajukan pertanyaan melalui ilustrasi kartu pertanyaan dan foto soal. Titik indikator pertama aktif, tombol Lewati terlihat, dan tombol utama bertuliskan Lanjut.','Tutorial halaman pertama dengan indikator pertama dan tombol Lanjut.'),
    ('Tutorial halaman kedua','tutorial2','Halaman kedua memperkenalkan jawaban dan dukungan melalui ilustrasi kartu jawaban. Indikator berpindah ke titik kedua. Tombol Lewati dan Lanjut tetap ditampilkan.','Tutorial halaman kedua dengan ilustrasi jawaban dan indikator kedua.'),
    ('Tutorial halaman ketiga','tutorial3','Halaman terakhir menampilkan ilustrasi jawaban terbaik dengan garis berwarna amber dan tambahan poin. Indikator ketiga aktif, tombol utama berubah menjadi Mulai, dan tombol Lewati tidak ditampilkan.','Tutorial halaman ketiga dengan tombol Mulai dan indikator ketiga.'),
]
for i,(label,key,explanation,caption) in enumerate(items):
    anchor=find(label)
    title(anchor,label,newpage=i>0)
    before(anchor,explanation)
    shot(anchor,key,caption,height=5.9 if i==2 else 6.3)
    remove(anchor)

find('Pemeriksaan build debug').text = ('Pemeriksaan build debug melalui task :app:assembleDebug berhasil setelah penyesuaian package dan kode tutorial. Screenshot hasil memperlihatkan status pilihan chip, header wave, tiga lencana, serta indikator dan tombol pada setiap halaman tutorial. Hasil visual tersebut melengkapi dokumentasi kode yang telah dikompilasi menjadi APK.')

# Penomoran gambar mengikuti urutan baca setelah penyisipan screenshot.
count=0
for para in doc.paragraphs:
    if para.style.name=='Caption' and para.text.startswith('Gambar '):
        count+=1
        para.text=re.sub(r'^Gambar \d+\.',f'Gambar {count}.',para.text)
assert not any('[Tempel screenshot' in p.text for p in doc.paragraphs)
assert len(doc.inline_shapes)==20
target=OUT/'Laporan_Pertemuan_9_TanyaBareng_Final.docx'
doc.save(target)
print(target)
print('Images:',len(doc.inline_shapes),'Captions:',count)
