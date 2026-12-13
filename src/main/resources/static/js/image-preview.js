function previewImages(input, targetId) {
  const target=document.getElementById(targetId);
  target.innerHTML="";
  Array.from(input.files).forEach(file=>{
    if(!file.type.startsWith("image/")) return;
    const reader=new FileReader();
    reader.onload=e=>{
      const img=document.createElement("img");
      img.src=e.target.result;
      target.appendChild(img);
    };
    reader.readAsDataURL(file);
  });
}
